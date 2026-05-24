<template>
  <div class="paper-management-container">
    <!-- 搜索区域：仅管理员和审核员可见 -->
    <el-card v-if="!isTeacher" class="search-card">
      <div class="search-header">
        <h2>论文管理</h2>
        <el-button type="primary" @click="handleAddPaper">添加论文</el-button>
      </div>
      <!-- 搜索表单 -->
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="教师姓名">
          <el-input v-model="searchForm.teacherName" placeholder="请输入教师姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="论文标题">
          <el-input v-model="searchForm.title" placeholder="请输入论文标题" clearable></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px;">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 教师视图：简化的头部 -->
    <el-card v-if="isTeacher" class="search-card">
      <div class="search-header">
        <h2>我的论文</h2>
        <el-button type="primary" @click="handleAddPaper">添加论文</el-button>
      </div>
    </el-card>

    <!-- 论文列表 -->
    <el-card class="list-card">
      <el-table :data="paperList" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="teacherName" label="教师姓名" min-width="100" v-if="!isTeacher"></el-table-column>
        <el-table-column prop="title" label="论文标题" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="journal" label="发表期刊" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="impactFactor" label="影响因子" width="100" align="center"></el-table-column>
        <el-table-column prop="publishDate" label="发表日期" width="120" align="center"></el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="证明材料" width="120" align="center">
          <template #default="scope">
            <el-link v-if="scope.row.hasAttachment" :href="downloadUrl(scope.row.id)" target="_blank" type="primary">查看附件</el-link>
            <span v-else>无</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEditPaper(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDeletePaper(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑论文对话框 -->
    <el-dialog :title="dialogType === 'add' ? '添加论文' : '编辑论文'" v-model="dialogVisible" width="650px">
      <el-form :model="paperForm" :rules="paperFormRules" ref="paperFormRef" label-width="100px">
        <el-form-item label="教师" prop="teacherId" v-if="!isTeacher">
          <el-select v-model="paperForm.teacherId" placeholder="请选择教师" filterable style="width: 100%">
            <el-option v-for="teacher in teacherOptions" :key="teacher.id" :label="teacher.realName + ' (' + teacher.department + ')'" :value="teacher.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="论文标题" prop="title">
          <el-input v-model="paperForm.title" placeholder="请输入论文标题"></el-input>
        </el-form-item>
        <el-form-item label="发表期刊" prop="journal">
          <el-input v-model="paperForm.journal" placeholder="请输入发表期刊"></el-input>
        </el-form-item>
        <el-form-item label="影响因子" prop="impactFactor">
          <el-input-number v-model="paperForm.impactFactor" :min="0" :precision="3" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="发表日期" prop="publishDate">
          <el-date-picker v-model="paperForm.publishDate" type="date" placeholder="选择发表日期" style="width: 100%" value-format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="paperForm.status" placeholder="请选择状态" style="width: 100%" :disabled="isTeacher">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
          <div v-if="isTeacher" class="status-note">
            <small>注：教师提交的论文默认为待审核状态</small>
          </div>
        </el-form-item>
        <!-- 证明材料上传（必填，手动校验） -->
        <el-form-item label="证明材料" required>
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :on-change="handleFileChange"
            :before-upload="beforeUpload"
            :limit="1"
            :file-list="fileList"
            :on-exceed="handleExceed"
          >
            <el-button size="small" type="primary">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">支持 pdf, doc, docx, jpg, png, zip 文件，不超过10MB（必填）</div>
            </template>
          </el-upload>
          <!-- 预览区域 -->
          <!-- 证明材料上传区域内的预览部分 -->
<div class="attachment-preview">
  <!-- 编辑时显示已有文件链接 -->
  <template v-if="dialogType === 'edit' && paperForm.existingAttachment && !paperForm.attachmentFile">
    <el-link :href="downloadUrl(paperForm.id)" target="_blank">查看当前证明材料</el-link>
    <el-button type="text" @click="removeExistingAttachment" style="margin-left: 10px;">删除当前文件</el-button>
  </template>
  <!-- 已选择新文件：使用辅助函数判断 -->
  <template v-else-if="isFile(paperForm.attachmentFile)">
    <span>已选择：{{ paperForm.attachmentFile.name }}</span>
    <el-button type="text" @click="clearSelectedFile">重新选择</el-button>
  </template>
</div>
          <!-- 手动校验错误提示 -->
          <div v-if="attachmentError" class="el-form-item__error">{{ attachmentError }}</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPaperForm" :loading="submitLoading">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import { useUserStore } from '../stores/user'

// -------------------- 用户权限 --------------------
const userStore = useUserStore()
const userRole = computed(() => userStore.userRole || localStorage.getItem('userRole'))
const isTeacher = computed(() => userRole.value === 'teacher')
const currentTeacherId = ref(null)

// 辅助函数：判断是否为 File 对象
const isFile = (value) => value && typeof value === 'object' && value instanceof File

// -------------------- 状态选项 --------------------
const statusOptions = [
  { value: 'pending', label: '待审核' },
  { value: 'approved', label: '已通过' },
  { value: 'rejected', label: '已拒绝' }
]

const getStatusType = (status) => {
  const map = { pending: 'warning', approved: 'success', rejected: 'danger' }
  return map[status] || 'info'
}
const getStatusText = (status) => {
  const map = { pending: '待审核', approved: '已通过', rejected: '已拒绝' }
  return map[status] || status
}

// -------------------- 搜索表单 --------------------
const searchForm = reactive({
  teacherName: '',
  title: '',
  status: ''
})

const paperList = ref([])
const loading = ref(false)
const teacherOptions = ref([])

// -------------------- 对话框相关 --------------------
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' or 'edit'
const paperFormRef = ref(null)
const submitLoading = ref(false)

// -------------------- 表单数据（含附件）--------------------
const paperForm = reactive({
  id: null,
  teacherId: '',
  title: '',
  journal: '',
  impactFactor: '',
  publishDate: '',
  status: 'pending',
  existingAttachment: false,   // 编辑时标记原附件是否存在
  attachmentFile: null         // 新选择的文件对象
})

const attachmentError = ref('')
const fileList = ref([])
const uploadRef = ref(null)

// -------------------- 表单验证规则（不含附件，附件单独校验）--------------------
const paperFormRules = {
  teacherId: [{ required: true, message: '请选择教师', trigger: 'change' }],
  title: [{ required: true, message: '请输入论文标题', trigger: 'blur' }],
  journal: [{ required: true, message: '请输入发表期刊', trigger: 'blur' }],
  impactFactor: [{ required: true, message: '请输入影响因子', trigger: 'blur' }],
  publishDate: [{ required: true, message: '请选择发表日期', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// -------------------- 网络请求 --------------------
const fetchCurrentTeacherId = async () => {
  if (!isTeacher.value) return
  try {
    let userId = userStore.userId
    if (!userId) {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        const userObj = JSON.parse(userStr)
        userId = userObj.id
      }
    }
    if (userId) {
      const response = await axios.get(`http://localhost:8081/api/teacher/getByUserId?userId=${userId}`)
      if (response.data.code === 200 && response.data.data) {
        currentTeacherId.value = response.data.data.teacher.id
      }
    }
  } catch (error) {
    console.error('获取教师ID失败', error)
  }
}

const fetchPaperList = async () => {
  loading.value = true
  try {
    const params = {}
    if (!isTeacher.value) {
      params.teacherName = searchForm.teacherName
      params.title = searchForm.title
      params.status = searchForm.status
    } else if (currentTeacherId.value) {
      params.teacherId = currentTeacherId.value
    }
    const response = await axios.post('http://localhost:8081/api/paper/list', params)
    if (response.data.code === 200 && Array.isArray(response.data.data)) {
      paperList.value = response.data.data.map(item => ({
        id: item.paper.id,
        teacherId: item.paper.teacherId,
        teacherName: item.teacherName,
        departmentName: item.departmentName,
        title: item.paper.title,
        journal: item.paper.journal,
        impactFactor: item.paper.impactFactor,
        publishDate: item.paper.publishDate,
        status: item.paper.status,
        hasAttachment: item.hasAttachment || false
      }))
      // 教师角色二次过滤（如果后端未完全过滤）
      if (isTeacher.value && currentTeacherId.value) {
        paperList.value = paperList.value.filter(p => p.teacherId === currentTeacherId.value)
      }
    } else {
      paperList.value = []
      ElMessage.error(response.data.msg || '获取列表失败')
    }
  } catch (error) {
    console.error('获取列表错误', error)
    ElMessage.error('获取论文列表失败')
  } finally {
    loading.value = false
  }
}

const fetchTeacherOptions = async () => {
  if (isTeacher.value) return
  try {
    const response = await axios.post('http://localhost:8081/api/teacher/list', {})
    if (response.data.code === 200) {
      teacherOptions.value = response.data.data.map(item => ({
        id: item.teacher.id,
        realName: item.user.realName,
        department: item.teacher.department
      }))
    } else {
      ElMessage.error(response.data.msg || '获取教师列表失败')
    }
  } catch (error) {
    console.error('获取教师列表错误', error)
  }
}

// -------------------- 搜索重置 --------------------
const handleSearch = () => fetchPaperList()
const resetSearch = () => {
  Object.keys(searchForm).forEach(k => searchForm[k] = '')
  fetchPaperList()
}

// -------------------- 表单重置 --------------------
const resetPaperForm = () => {
  if (paperFormRef.value) paperFormRef.value.resetFields()
  paperForm.id = null
  paperForm.teacherId = ''
  paperForm.title = ''
  paperForm.journal = ''
  paperForm.impactFactor = ''
  paperForm.publishDate = ''
  paperForm.status = 'pending'
  paperForm.existingAttachment = false
  paperForm.attachmentFile = null
  fileList.value = []
  attachmentError.value = ''
}

const handleAddPaper = () => {
  dialogType.value = 'add'
  resetPaperForm()
  if (isTeacher.value && currentTeacherId.value) {
    paperForm.teacherId = currentTeacherId.value
  }
  dialogVisible.value = true
}

const handleEditPaper = (row) => {
  dialogType.value = 'edit'
  paperForm.id = row.id
  paperForm.teacherId = row.teacherId
  paperForm.title = row.title
  paperForm.journal = row.journal
  paperForm.impactFactor = row.impactFactor
  paperForm.publishDate = row.publishDate
  paperForm.status = row.status
  paperForm.existingAttachment = row.hasAttachment  // 关键：从列表行获取是否有附件
  paperForm.attachmentFile = null
  fileList.value = []
  attachmentError.value = ''
  dialogVisible.value = true
}

// -------------------- 文件上传组件事件 --------------------
const handleFileChange = (file) => {
  attachmentError.value = ''
  if (!file.raw) {
    attachmentError.value = '文件无效或类型不支持'
    return
  }
  paperForm.attachmentFile = file.raw
  fileList.value = [file]
  paperFormRef.value?.clearValidate()
}

const beforeUpload = (file) => {
  const allowedTypes = [
    'application/pdf', 'image/jpeg', 'image/png',
    'application/msword', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    'application/zip', 'application/x-zip-compressed', 'application/x-zip'
  ]
  const isAllowType = allowedTypes.includes(file.type)
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isAllowType) {
    ElMessage.error('只支持 pdf, jpg, png, doc, docx, zip 格式')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过 10MB')
    return false
  }
  return true
}

const handleExceed = () => ElMessage.warning('只能上传一个证明材料，请先删除已选中的文件')

const clearSelectedFile = () => {
  paperForm.attachmentFile = null
  fileList.value = []
  attachmentError.value = ''
  paperFormRef.value?.clearValidate()
}

const removeExistingAttachment = () => {
  paperForm.existingAttachment = false
  paperForm.attachmentFile = null
  fileList.value = []
  attachmentError.value = ''
  paperFormRef.value?.clearValidate()
}

// 手动校验附件
const validateAttachment = () => {
  if (dialogType.value === 'add') {
    if (!paperForm.attachmentFile) {
      attachmentError.value = '请上传证明材料'
      return false
    }
  } else {
    if (!paperForm.attachmentFile && !paperForm.existingAttachment) {
      attachmentError.value = '请上传证明材料'
      return false
    }
  }
  attachmentError.value = ''
  return true
}

// -------------------- 提交表单（FormData）--------------------
const submitPaperForm = async () => {
  if (!validateAttachment()) return
  try {
    await paperFormRef.value.validate()
  } catch (err) {
    ElMessage.error('请正确填写所有必填项')
    return
  }
  submitLoading.value = true
  try {
    const formData = new FormData()
    const paperData = {
      id: paperForm.id,
      teacherId: paperForm.teacherId,
      title: paperForm.title,
      journal: paperForm.journal,
      impactFactor: paperForm.impactFactor,
      publishDate: paperForm.publishDate,
      status: paperForm.status
    }
    formData.append('paper', new Blob([JSON.stringify(paperData)], { type: 'application/json' }))
    if (isFile(paperForm.attachmentFile)) {
      formData.append('file', paperForm.attachmentFile)
    } else if (dialogType.value === 'edit' && !paperForm.existingAttachment) {
      formData.append('deleteAttachment', '1')
    }
    const url = dialogType.value === 'add' ? '/api/paper/add' : '/api/paper/update'
    const response = await axios.post(`http://localhost:8081${url}`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (response.data.code === 200) {
      ElMessage.success(dialogType.value === 'add' ? '添加论文成功' : '编辑论文成功')
      dialogVisible.value = false
      fetchPaperList()
    } else {
      ElMessage.error(response.data.msg || '操作失败')
    }
  } catch (error) {
    console.error('提交错误', error)
    if (error.response) {
      ElMessage.error(`请求失败: ${error.response.status} ${error.response.statusText}`)
    } else if (error.request) {
      ElMessage.error('网络错误，请检查后端服务是否启动')
    } else {
      ElMessage.error(error.message || '提交失败，请重试')
    }
  } finally {
    submitLoading.value = false
  }
}

// -------------------- 删除论文 --------------------
const handleDeletePaper = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除论文 "${row.title}"？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const params = new URLSearchParams()
    params.append('id', row.id)
    const response = await axios.post('http://localhost:8081/api/paper/delete', params)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      fetchPaperList()
    } else {
      ElMessage.error(response.data.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

// 下载附件 URL
const downloadUrl = (paperId) => `http://localhost:8081/api/paper/attachment/${paperId}`

// -------------------- 初始化 --------------------
onMounted(async () => {
  await fetchCurrentTeacherId()
  await fetchPaperList()
  if (!isTeacher.value) await fetchTeacherOptions()
})
</script>

<style scoped>
.paper-management-container { padding: 20px; }
.search-card { margin-bottom: 20px; }
.search-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.search-form { margin-top: 15px; }
.list-card { margin-bottom: 20px; }
.operation-buttons { display: flex; justify-content: center; gap: 10px; }
.dialog-footer { display: flex; justify-content: flex-end; }
.attachment-preview { margin-top: 8px; }
.attachment-preview .el-link { margin-right: 12px; }
.status-note { margin-top: 4px; color: #909399; }
.el-form-item__error { color: #f56c6c; font-size: 12px; line-height: 1; padding-top: 4px; }
:deep(.el-table) { border-radius: 4px; overflow: hidden; }
:deep(.el-table th) { background-color: #f5f7fa; color: #606266; font-weight: bold; }
:deep(.el-table--border .el-table__cell) { border-right: 1px solid #ebeef5; }
:deep(.el-table__row:hover td) { background-color: #f5f7fa; }
</style>