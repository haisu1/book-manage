<template>
  <div class="books-container">
    <el-card>
      <div class="search-bar">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索书名、作者、ISBN..."
          style="width: 300px; margin-right: 12px"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="searchForm.category" placeholder="选择分类" style="width: 150px; margin-right: 12px" clearable>
          <el-option v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button v-if="isAdmin" type="success" @click="handleAdd" style="margin-left: auto">
          <el-icon><Plus /></el-icon>
          新增图书
        </el-button>
      </div>

      <el-table :data="bookList" style="width: 100%; margin-top: 16px" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="书名" min-width="180">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">
              {{ row.title }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column prop="isbn" label="ISBN" width="150" />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisher" label="出版社" width="120" />
        <el-table-column label="库存" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.stock > 0" type="success" size="small">{{ row.stock }}</el-tag>
            <el-tag v-else type="danger" size="small">无货</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="书架位置" width="100" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success" size="small">上架</el-tag>
            <el-tag v-else type="info" size="small">下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="handleView(row)">详情</el-button>
            <el-button v-if="!isAdmin && row.stock > 0 && row.status === 1" size="small" type="success" link @click="handleBorrow(row)">借阅</el-button>
            <el-button v-if="isAdmin" size="small" type="warning" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="isAdmin && row.status === 1" size="small" type="info" link @click="handleOffShelf(row)">下架</el-button>
            <el-button v-if="isAdmin && row.status === 0" size="small" type="success" link @click="handleOnShelf(row)">上架</el-button>
            <el-button v-if="isAdmin" size="small" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchBooks"
          @current-change="fetchBooks"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="图书详情" width="600px">
      <el-descriptions :column="2" border v-if="currentBook">
        <el-descriptions-item label="书名">{{ currentBook.title }}</el-descriptions-item>
        <el-descriptions-item label="作者">{{ currentBook.author }}</el-descriptions-item>
        <el-descriptions-item label="ISBN">{{ currentBook.isbn }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ currentBook.category }}</el-descriptions-item>
        <el-descriptions-item label="出版社">{{ currentBook.publisher }}</el-descriptions-item>
        <el-descriptions-item label="出版日期">{{ currentBook.publishDate }}</el-descriptions-item>
        <el-descriptions-item label="库存">{{ currentBook.stock }}</el-descriptions-item>
        <el-descriptions-item label="书架位置">{{ currentBook.location }}</el-descriptions-item>
        <el-descriptions-item label="简介" :span="2">{{ currentBook.description }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button v-if="!isAdmin && currentBook?.stock > 0 && currentBook?.status === 1" type="primary" @click="handleBorrow(currentBook)">借阅</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="formVisible" :title="isEdit ? '编辑图书' : '新增图书'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="书名" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="form.author" />
        </el-form-item>
        <el-form-item label="ISBN" prop="isbn">
          <el-input v-model="form.isbn" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" style="width: 100%">
            <el-option v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
          </el-select>
        </el-form-item>
        <el-form-item label="出版社" prop="publisher">
          <el-input v-model="form.publisher" />
        </el-form-item>
        <el-form-item label="出版日期" prop="publishDate">
          <el-date-picker v-model="form.publishDate" type="date" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="书架位置" prop="location">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { searchBooks, getCategories, addBook, updateBook, deleteBook, offShelf, onShelf } from '@/api/book'
import { borrowBook } from '@/api/borrow'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

const loading = ref(false)
const bookList = ref([])
const categories = ref([])
const detailVisible = ref(false)
const formVisible = ref(false)
const isEdit = ref(false)
const currentBook = ref(null)
const formRef = ref(null)

const searchForm = reactive({
  keyword: '',
  category: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  title: '',
  author: '',
  isbn: '',
  category: '',
  publisher: '',
  publishDate: '',
  stock: 0,
  location: '',
  description: '',
  status: 1
})

const rules = {
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  isbn: [{ required: true, message: '请输入ISBN', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

onMounted(() => {
  fetchBooks()
  fetchCategories()
})

async function fetchCategories() {
  try {
    categories.value = await getCategories()
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

async function fetchBooks() {
  loading.value = true
  try {
    const res = await searchBooks({
      ...searchForm,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    bookList.value = res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取图书列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.pageNum = 1
  fetchBooks()
}

function handleView(row) {
  currentBook.value = row
  detailVisible.value = true
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    title: '',
    author: '',
    isbn: '',
    category: '',
    publisher: '',
    publishDate: '',
    stock: 0,
    location: '',
    description: '',
    status: 1
  })
  formVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, row)
  formVisible.value = true
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除这本图书吗？', '提示', {
      type: 'warning'
    })
    await deleteBook(row.id)
    ElMessage.success('删除成功')
    fetchBooks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

async function handleOffShelf(row) {
  try {
    await ElMessageBox.confirm(`确定要下架《${row.title}》吗？下架后读者将无法借阅。`, '提示', {
      type: 'warning'
    })
    await offShelf(row.id)
    ElMessage.success('下架成功')
    fetchBooks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('下架失败:', error)
    }
  }
}

async function handleOnShelf(row) {
  try {
    await ElMessageBox.confirm(`确定要上架《${row.title}》吗？`, '提示', {
      type: 'info'
    })
    await onShelf(row.id)
    ElMessage.success('上架成功')
    fetchBooks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('上架失败:', error)
    }
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          await updateBook(form)
          ElMessage.success('更新成功')
        } else {
          await addBook(form)
          ElMessage.success('添加成功')
        }
        formVisible.value = false
        fetchBooks()
      } catch (error) {
        console.error('提交失败:', error)
      }
    }
  })
}

async function handleBorrow(book) {
  try {
    await ElMessageBox.confirm(`确定要借阅《${book.title}》吗？`, '提示', {
      type: 'info'
    })
    await borrowBook(book.id)
    ElMessage.success('借阅成功')
    fetchBooks()
    detailVisible.value = false
  } catch (error) {
    if (error !== 'cancel') {
      console.error('借阅失败:', error)
    }
  }
}
</script>

<style scoped lang="scss">
.books-container {
  .search-bar {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
