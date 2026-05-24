<template>
  <div class="patent-management-container">
    <!-- 搜索区域：仅管理员和审核员可见 -->
    <el-card v-if="!isTeacher" class="search-card">
      <div class="search-header">
        <h2>专利管理</h2>
        <el-button type="primary" @click="handleAddPatent">添加专利</el-button>
      </div>
      
      <!-- 搜索表单 -->
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="教师姓名">
          <el-input v-model="searchForm.teacherName" placeholder="请输入教师姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="专利名称">
          <el-input v-model="searchForm.name" placeholder="请输入专利名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="专利类型">
          <el-select v-model="searchForm.type" placeholder="请选择专利类型" clearable style="width: 120px;">
            <el-option v-for="item in patentTypeOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="授权号">
          <el-input v-model="searchForm.authorizationNumber" placeholder="请输入授权号" clearable></el-input>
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
        <h2>我的专利</h2>
        <el-button type="primary" @click="handleAddPatent">添加专利</el-button>
      </div>
    </el-card>

    <!-- 专利列表 -->
    <el-card class="list-card">
      <el-table 
        :data="patentList" 
        style="width: 100%" 
        v-loading="loading" 
        border
      >
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="teacherName" label="教师姓名" min-width="100" v-if="!isTeacher"></el-table-column>
        <el-table-column prop="name" label="专利名称" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="type" label="专利类型" width="120" align="center">
          <template #default="scope">
            <el-tag :type="getPatentTypeTag(scope.row.type)">{{ getPatentTypeText(scope.row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="authorizationNumber" label="授权号" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="authorizationDate" label="授权日期" width="120" align="center"></el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <!-- 新增证明材料列 -->
        <el-table-column label="证明材料" width="120" align="center">
          <template #default="scope">
            <el-link v-if="scope.row.hasAttachment" :href="downloadUrl(scope.row.id)" target="_blank" type="primary">查看附件</el-link>
            <span v-else>无</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="scope">
            <div class="operation-buttons">
              <el-button type="primary" size="small" @click="handleEditPatent(scope.row)">编辑</el-button>
              <el-button type="danger" size="small" @click="handleDeletePatent(scope.row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑专利对话框 -->
    <el-dialog 
      :title="dialogType === 'add' ? '添加专利' : '编辑专利'" 
      v-model="dialogVisible" 
      width="650px"
    >
      <el-form 
        :model="patentForm" 
        :rules="patentFormRules" 
        ref="patentFormRef" 
        label-width="100px"
      >
        <el-form-item label="教师" prop="teacherId" v-if="!isTeacher">
          <el-select v-model="patentForm.teacherId" placeholder="请选择教师" filterable style="width: 100%">
            <el-option 
              v-for="teacher in teacherOptions" 
              :key="teacher.id" 
              :label="teacher.realName + ' (' + teacher.department + ')'" 
              :value="teacher.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="专利名称" prop="name">
          <el-input v-model="patentForm.name" placeholder="请输入专利名称"></el-input>
        </el-form-item>
        <el-form-item label="专利类型" prop="type">
          <el-select v-model="patentForm.type" placeholder="请选择专利类型" style="width: 100%">
            <el-option v-for="item in patentTypeOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="授权号" prop="authorizationNumber">
          <el-input v-model="patentForm.authorizationNumber" placeholder="请输入授权号"></el-input>
        </el-form-item>
        <el-form-item label="授权日期" prop="authorizationDate">
          <el-date-picker v-model="patentForm.authorizationDate" type="date" placeholder="选择授权日期" style="width: 100%" value-format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select 
            v-model="patentForm.status" 
            placeholder="请选择状态" 
            style="width: 100%"
            :disabled="isTeacher">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
          <div v-if="isTeacher" class="status-note">
            <small>注：教师提交的专利默认为待审核状态</small>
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
          <div class="attachment-preview">
            <!-- 编辑时显示已有文件 -->
            <template v-if="dialogType === 'edit' && patentForm.existingAttachment && !patentForm.attachmentFile">
              <el-link :href="downloadUrl(patentForm.id)" target="_blank">查看当前证明材料</el-link>
              <el-button type="text" @click="removeExistingAttachment" style="margin-left: 10px;">删除当前文件</el-button>
            </template>
            <!-- 已选择新文件 -->
            <template v-else-if="isFile(patentForm.attachmentFile)">
              <span>已选择：{{ patentForm.attachmentFile.name }}</span>
              <el-button type="text" @click="clearSelectedFile">重新选择</el-button>
            </template>
          </div>
          <div v-if="attachmentError" class="el-form-item__error">{{ attachmentError }}</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPatentForm" :loading="submitLoading">确定</el-button>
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

// -------------------- 辅助函数 --------------------
const isFile = (value) => value && typeof value === 'object' && value instanceof File

// -------------------- 用户权限 --------------------
const userStore = useUserStore()
const userRole = computed(() => userStore.userRole || localStorage.getItem('userRole'))
const isTeacher = computed(() => userRole.value === 'teacher')
const currentTeacherId = ref(null)

// -------------------- 专利类型 --------------------
const patentTypeOptions = [
  { value: 'invention', label: '发明专利' },
  { value: 'utility_model', label: '实用新型' }
]
const getPatentTypeText = (type) => {
  const typeMap = { invention: '发明专利', utility_model: '实用新型' }
  return typeMap[type] || type
}
const getPatentTypeTag = (type) => {
  const typeMap = { invention: 'danger', utility_model: 'warning' }
  return typeMap[type] || 'info'
}

// -------------------- 状态 --------------------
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
  name: '',
  type: '',
  authorizationNumber: '',
  status: ''
})

const patentList = ref([])
const loading = ref(false)
const teacherOptions = ref([])

// -------------------- 对话框相关 --------------------
const dialogVisible = ref(false)
const dialogType = ref('add')
const patentFormRef = ref(null)
const submitLoading = ref(false)

// -------------------- 表单数据（含附件）--------------------
const patentForm = reactive({
  id: null,
  teacherId: '',
  name: '',
  type: '',
  authorizationNumber: '',
  authorizationDate: '',
  status: 'pending',
  existingAttachment: false,   // 编辑时标记原附件是否存在
  attachmentFile: null         // 新选择的文件对象
})

const attachmentError = ref('')
const fileList = ref([])
const uploadRef = ref(null)

// -------------------- 表单验证规则（不含附件）--------------------
const patentFormRules = {
  teacherId: [{ required: true, message: '请选择教师', trigger: 'change' }],
  name: [{ required: true, message: '请输入专利名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择专利类型', trigger: 'change' }],
  authorizationNumber: [{ required: true, message: '请输入授权号', trigger: 'blur' }],
  authorizationDate: [{ required: true, message: '请选择授权日期', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// -------------------- 网络请求 --------------------
const fetchCurrentTeacherId = async () => {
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
        return currentTeacherId.value
      }
    }
  } catch (error) {
    console.error('获取教师ID失败', error)
  }
  return null
}

const fetchPatentList = async () => {
  loading.value = true
  try {
    const params = {}
    if (!isTeacher.value) {
      params.teacherName = searchForm.teacherName
      params.name = searchForm.name
      params.type = searchForm.type
      params.authorizationNumber = searchForm.authorizationNumber
      params.status = searchForm.status
    }
    const response = await axios.post('http://localhost:8081/api/patent/list', params)
    if (response.data.code === 200 && Array.isArray(response.data.data)) {
      let allPatents = response.data.data.map(item => ({
        id: item.patent.id,
        teacherId: item.patent.teacherId,
        teacherName: item.teacherName,
        departmentName: item.departmentName,
        name: item.patent.name,
        type: item.patent.type,
        authorizationNumber: item.patent.authorizationNumber,
        authorizationDate: item.patent.authorizationDate,
        status: item.patent.status,
        hasAttachment: item.hasAttachment || false   // 从后端获取
      }))
      if (isTeacher.value && currentTeacherId.value) {
        patentList.value = allPatents.filter(p => p.teacherId === currentTeacherId.value)
      } else {
        patentList.value = allPatents
      }
    } else {
      patentList.value = []
      ElMessage.error(response.data.msg || '获取列表失败')
    }
  } catch (error) {
    console.error('获取列表错误', error)
    ElMessage.error('获取专利列表失败')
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
const handleSearch = () => fetchPatentList()
const resetSearch = () => {
  Object.keys(searchForm).forEach(k => searchForm[k] = '')
  fetchPatentList()
}

// -------------------- 表单重置 --------------------
const resetPatentForm = () => {
  if (patentFormRef.value) patentFormRef.value.resetFields()
  patentForm.id = null
  patentForm.teacherId = ''
  patentForm.name = ''
  patentForm.type = ''
  patentForm.authorizationNumber = ''
  patentForm.authorizationDate = ''
  patentForm.status = 'pending'
  patentForm.existingAttachment = false
  patentForm.attachmentFile = null
  fileList.value = []
  attachmentError.value = ''
}

const handleAddPatent = () => {
  dialogType.value = 'add'
  resetPatentForm()
  if (isTeacher.value && currentTeacherId.value) {
    patentForm.teacherId = currentTeacherId.value
  }
  dialogVisible.value = true
}

const handleEditPatent = (row) => {
  dialogType.value = 'edit'
  patentForm.id = row.id
  patentForm.teacherId = row.teacherId
  patentForm.name = row.name
  patentForm.type = row.type
  patentForm.authorizationNumber = row.authorizationNumber
  patentForm.authorizationDate = row.authorizationDate
  patentForm.status = row.status
  patentForm.existingAttachment = row.hasAttachment   // 从列表行获取
  patentForm.attachmentFile = null
  fileList.value = []
  attachmentError.value = ''
  dialogVisible.value = true
}

// -------------------- 文件上传相关 --------------------
const handleFileChange = (file) => {
  attachmentError.value = ''
  if (!file.raw) {
    attachmentError.value = '文件无效或类型不支持'
    return
  }
  patentForm.attachmentFile = file.raw
  fileList.value = [file]
  patentFormRef.value?.clearValidate()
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
  patentForm.attachmentFile = null
  fileList.value = []
  attachmentError.value = ''
  patentFormRef.value?.clearValidate()
}

const removeExistingAttachment = () => {
  patentForm.existingAttachment = false
  patentForm.attachmentFile = null
  fileList.value = []
  attachmentError.value = ''
  patentFormRef.value?.clearValidate()
}

// 手动校验附件
const validateAttachment = () => {
  if (dialogType.value === 'add') {
    if (!patentForm.attachmentFile) {
      attachmentError.value = '请上传证明材料'
      return false
    }
  } else {
    if (!patentForm.attachmentFile && !patentForm.existingAttachment) {
      attachmentError.value = '请上传证明材料'
      return false
    }
  }
  attachmentError.value = ''
  return true
}

// -------------------- 提交表单（FormData）--------------------
const submitPatentForm = async () => {
  if (!validateAttachment()) return
  try {
    await patentFormRef.value.validate()
  } catch (err) {
    ElMessage.error('请正确填写所有必填项')
    return
  }
  submitLoading.value = true
  try {
    const formData = new FormData()
    const patentData = {
      id: patentForm.id,
      teacherId: patentForm.teacherId,
      name: patentForm.name,
      type: patentForm.type,
      authorizationNumber: patentForm.authorizationNumber,
      authorizationDate: patentForm.authorizationDate,
      status: patentForm.status
    }
    formData.append('patent', new Blob([JSON.stringify(patentData)], { type: 'application/json' }))
    if (isFile(patentForm.attachmentFile)) {
      formData.append('file', patentForm.attachmentFile)
    } else if (dialogType.value === 'edit' && !patentForm.existingAttachment) {
      formData.append('deleteAttachment', '1')
    }
    const url = dialogType.value === 'add' 
      ? 'http://localhost:8081/api/patent/add'
      : 'http://localhost:8081/api/patent/update'
    const response = await axios.post(url, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (response.data.code === 200) {
      ElMessage.success(dialogType.value === 'add' ? '添加专利成功' : '编辑专利成功')
      dialogVisible.value = false
      fetchPatentList()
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

// -------------------- 删除专利 --------------------
const handleDeletePatent = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除专利 "${row.name}"？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const params = new URLSearchParams()
    params.append('id', row.id)
    const response = await axios.post('http://localhost:8081/api/patent/delete', params)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      fetchPatentList()
    } else {
      ElMessage.error(response.data.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

// 下载附件 URL
const downloadUrl = (patentId) => `http://localhost:8081/api/patent/attachment/${patentId}`

// -------------------- 初始化 --------------------
onMounted(async () => {
  if (isTeacher.value) await fetchCurrentTeacherId()
  await fetchPatentList()
  if (!isTeacher.value) await fetchTeacherOptions()
})
</script>

<style scoped>
.patent-management-container {
  padding: 20px;
}
.search-card {
  margin-bottom: 20px;
}
.search-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.search-form {
  margin-top: 15px;
}
.list-card {
  margin-bottom: 20px;
}
.operation-buttons {
  display: flex;
  justify-content: center;
  gap: 10px;
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
}
.attachment-preview {
  margin-top: 8px;
}
.attachment-preview .el-link {
  margin-right: 12px;
}
.status-note {
  margin-top: 4px;
  color: #909399;
}
.el-form-item__error {
  color: #f56c6c;
  font-size: 12px;
  line-height: 1;
  padding-top: 4px;
}
:deep(.el-table) {
  border-radius: 4px;
  overflow: hidden;
}
:deep(.el-table th) {
  background-color: #f5f7fa;
  color: #606266;
  font-weight: bold;
}
:deep(.el-table--border .el-table__cell) {
  border-right: 1px solid #ebeef5;
}
:deep(.el-table__row:hover td) {
  background-color: #f5f7fa;
}
</style>