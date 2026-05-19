<template>
  <div class="borrows-container">
    <el-card>
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="我的借阅" name="my">
          <div class="tab-header">
            <el-tag type="warning" effect="dark" v-if="overdueCount > 0">
              逾期 {{ overdueCount }} 本
            </el-tag>
          </div>
          <el-table :data="borrowList" style="width: 100%; margin-top: 16px" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="bookTitle" label="书名" min-width="180" />
            <el-table-column prop="bookAuthor" label="作者" width="120" />
            <el-table-column prop="bookIsbn" label="ISBN" width="150" />
            <el-table-column label="借阅日期" width="120">
              <template #default="{ row }">
                {{ formatDate(row.borrowTime) }}
              </template>
            </el-table-column>
            <el-table-column label="应还日期" width="120">
              <template #default="{ row }">
                <span :class="{ 'text-danger': isOverdue(row) }">
                  {{ formatDate(row.dueTime) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="归还日期" width="120">
              <template #default="{ row }">
                {{ row.returnTime ? formatDate(row.returnTime) : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.status === 0" type="warning" size="small">借阅中</el-tag>
                <el-tag v-else-if="row.status === 1" type="success" size="small">已归还</el-tag>
                <el-tag v-else-if="row.status === 2" type="danger" size="small">已逾期</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 0" size="small" type="success" link @click="handleReturn(row)">
                  归还
                </el-button>
                <el-button v-if="row.status === 0" size="small" type="primary" link @click="handleRenew(row)">
                  续借
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="全部记录" name="all" v-if="isAdmin">
          <el-table :data="borrowList" style="width: 100%; margin-top: 16px" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="借阅人" width="120" />
            <el-table-column prop="bookTitle" label="书名" min-width="180" />
            <el-table-column prop="bookAuthor" label="作者" width="120" />
            <el-table-column label="借阅日期" width="120">
              <template #default="{ row }">
                {{ formatDate(row.borrowTime) }}
              </template>
            </el-table-column>
            <el-table-column label="应还日期" width="120">
              <template #default="{ row }">
                <span :class="{ 'text-danger': isOverdue(row) }">
                  {{ formatDate(row.dueTime) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="归还日期" width="120">
              <template #default="{ row }">
                {{ row.returnTime ? formatDate(row.returnTime) : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.status === 0" type="warning" size="small">借阅中</el-tag>
                <el-tag v-else-if="row.status === 1" type="success" size="small">已归还</el-tag>
                <el-tag v-else-if="row.status === 2" type="danger" size="small">已逾期</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="逾期提醒" name="overdue" v-if="isAdmin">
          <el-table :data="overdueList" style="width: 100%; margin-top: 16px" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="借阅人" width="120" />
            <el-table-column prop="email" label="邮箱" width="200" />
            <el-table-column prop="bookTitle" label="书名" min-width="180" />
            <el-table-column label="借阅日期" width="120">
              <template #default="{ row }">
                {{ formatDate(row.borrowTime) }}
              </template>
            </el-table-column>
            <el-table-column label="应还日期" width="120">
              <template #default="{ row }">
                <span class="text-danger">
                  {{ formatDate(row.dueTime) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="逾期天数" width="100" align="center">
              <template #default="{ row }">
                <el-tag type="danger" size="small">{{ getOverdueDays(row) }} 天</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchBorrows"
          @current-change="fetchBorrows"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { useUserStore } from '@/stores/user'
import { getMyBorrowRecords, getAllBorrowRecords, getOverdueRecords, returnBook, renewBook } from '@/api/borrow'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

const loading = ref(false)
const activeTab = ref('my')
const borrowList = ref([])
const overdueList = ref([])
const overdueCount = ref(0)

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

function formatDate(date) {
  return dayjs(date).format('YYYY-MM-DD')
}

function isOverdue(row) {
  if (row.status === 2) return true
  if (row.status !== 0) return false
  return dayjs().isAfter(dayjs(row.dueTime))
}

function getOverdueDays(row) {
  return dayjs().diff(dayjs(row.dueTime), 'day')
}

function handleTabChange(tab) {
  pagination.pageNum = 1
  fetchBorrows()
}

async function fetchBorrows() {
  loading.value = true
  try {
    let res
    if (activeTab.value === 'my') {
      res = await getMyBorrowRecords({ pageNum: pagination.pageNum, pageSize: pagination.pageSize })
    } else if (activeTab.value === 'all') {
      res = await getAllBorrowRecords({ pageNum: pagination.pageNum, pageSize: pagination.pageSize })
    } else if (activeTab.value === 'overdue') {
      overdueList.value = await getOverdueRecords()
      pagination.total = overdueList.value.length
      loading.value = false
      return
    }
    borrowList.value = (res.records || []).map(r => {
      if (r.status === 0 && dayjs().isAfter(dayjs(r.dueTime))) {
        return { ...r, status: 2 }
      }
      return r
    })
    pagination.total = res.total || 0
    
    if (activeTab.value === 'my') {
      overdueCount.value = borrowList.value.filter(r => r.status === 2).length
    }
  } catch (error) {
    console.error('获取借阅记录失败:', error)
  } finally {
    loading.value = false
  }
}

async function handleReturn(row) {
  try {
    await ElMessageBox.confirm(`确定要归还《${row.bookTitle}》吗？`, '提示', {
      type: 'info'
    })
    await returnBook(row.id)
    ElMessage.success('归还成功')
    fetchBorrows()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('归还失败:', error)
    }
  }
}

async function handleRenew(row) {
  try {
    await ElMessageBox.confirm(`确定要续借《${row.bookTitle}》吗？`, '提示', {
      type: 'info'
    })
    await renewBook(row.id)
    ElMessage.success('续借成功')
    fetchBorrows()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('续借失败:', error)
    }
  }
}

onMounted(() => {
  fetchBorrows()
})
</script>

<style scoped lang="scss">
.borrows-container {
  .tab-header {
    margin-bottom: 16px;
  }

  .text-danger {
    color: #f56c6c;
    font-weight: 500;
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
