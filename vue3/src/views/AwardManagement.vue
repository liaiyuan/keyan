<template>
  <div class="award-management-container">
    <!-- 搜索区域：仅管理员和审核员可见 -->
    <el-card v-if="!isTeacher" class="search-card">
      <div class="search-header">
        <h2>获奖管理</h2>
        <el-button type="primary" @click="handleAddAward">添加获奖</el-button>
      </div>
      
      <!-- 搜索表单 -->
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="教师姓名">
          <el-input v-model="searchForm.teacherName" placeholder="请输入教师姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="获奖名称">
          <el-input v-model="searchForm.name" placeholder="请输入获奖名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="奖项等级">
          <el-select v-model="searchForm.level" placeholder="请选择奖项等级" clearable style="width: 120px;">
            <el-option v-for="item in awardLevelOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="颁发单位">
          <el-input v-model="searchForm.issuingUnit" placeholder="请输入颁发单位" clearable></el-input>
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
        <h2>我的获奖</h2>
        <el-button type="primary" @click="handleAddAward">添加获奖</el-button>
      </div>
    </el-card>

    <!-- 获奖列表 -->
    <el-card class="list-card">
      <el-table 
        :data="awardList" 
        style="width: 100%" 
        v-loading="loading" 
        border
      >
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="teacherName" label="教师姓名" min-width="100" v-if="!isTeacher"></el-table-column>
        <el-table-column prop="name" label="获奖名称" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="level" label="奖项等级" width="120" align="center">
          <template #default="scope">
            <el-tag :type="getAwardLevelTag(scope.row.level)">{{ getAwardLevelText(scope.row.level) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="issuingUnit" label="颁发单位" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="awardDate" label="获奖日期" width="120" align="center"></el-table-column>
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
              <el-button type="primary" size="small" @click="handleEditAward(scope.row)">编辑</el-button>
              <el-button type="danger" size="small" @click="handleDeleteAward(scope.row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑获奖对话框 -->
    <el-dialog 
      :title="dialogType === 'add' ? '添加获奖' : '编辑获奖'" 
      v-model="dialogVisible" 
      width="650px"
    >
      <el-form 
        :model="awardForm" 
        :rules="awardFormRules" 
        ref="awardFormRef" 
        label-width="100px"
      >
        <el-form-item label="教师" prop="teacherId" v-if="!isTeacher">
          <el-select v-model="awardForm.teacherId" placeholder="请选择教师" filterable style="width: 100%">
            <el-option 
              v-for="teacher in teacherOptions" 
              :key="teacher.id" 
              :label="teacher.realName + ' (' + teacher.department + ')'" 
              :value="teacher.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="获奖名称" prop="name">
          <el-input v-model="awardForm.name" placeholder="请输入获奖名称"></el-input>
        </el-form-item>
        <el-form-item label="奖项等级" prop="level">
          <el-select v-model="awardForm.level" placeholder="请选择奖项等级" style="width: 100%">
            <el-option v-for="item in awardLevelOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="颁发单位" prop="issuingUnit">
          <el-input v-model="awardForm.issuingUnit" placeholder="请输入颁发单位"></el-input>
        </el-form-item>
        <el-form-item label="获奖日期" prop="awardDate">
          <el-date-picker v-model="awardForm.awardDate" type="date" placeholder="选择获奖日期" style="width: 100%" value-format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select 
            v-model="awardForm.status" 
            placeholder="请选择状态" 
            style="width: 100%"
            :disabled="isTeacher">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
          <div v-if="isTeacher" class="status-note">
            <small>注：教师提交的获奖默认为待审核状态</small>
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
            <template v-if="dialogType === 'edit' && awardForm.existingAttachment && !awardForm.attachmentFile">
              <el-link :href="downloadUrl(awardForm.id)" target="_blank">查看当前证明材料</el-link>
              <el-button type="text" @click="removeExistingAttachment" style="margin-left: 10px;">删除当前文件</el-button>
            </template>
            <template v-else-if="isFile(awardForm.attachmentFile)">
              <span>已选择：{{ awardForm.attachmentFile.name }}</span>
              <el-button type="text" @click="clearSelectedFile">重新选择</el-button>
            </template>
          </div>
          <div v-if="attachmentError" class="el-form-item__error">{{ attachmentError }}</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAwardForm" :loading="submitLoading">确定</el-button>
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

// 辅助函数：判断是否为 File 对象
const isFile = (value) => value && typeof value === 'object' && value instanceof File

// -------------------- 用户权限 --------------------
const userStore = useUserStore()
const userRole = computed(() => userStore.userRole || localStorage.getItem('userRole'))
const isTeacher = computed(() => userRole.value === 'teacher')
const currentTeacherId = ref(null)

// -------------------- 奖项等级 --------------------
const awardLevelOptions = [
  { value: 'national', label: '国家级' },
  { value: 'provincial', label: '省级' }
]
const getAwardLevelTag = (level) => {
  const map = { national: 'danger', provincial: 'warning' }
  return map[level] || 'info'
}
const getAwardLevelText = (level) => {
  const map = { national: '国家级', provincial: '省级' }
  return map[level] || level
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
  level: '',
  issuingUnit: '',
  status: ''
})

const awardList = ref([])
const loading = ref(false)
const teacherOptions = ref([])

// -------------------- 对话框相关 --------------------
const dialogVisible = ref(false)
const dialogType = ref('add')
const awardFormRef = ref(null)
const submitLoading = ref(false)

// -------------------- 表单数据（含附件）--------------------
const awardForm = reactive({
  id: null,
  teacherId: '',
  name: '',
  level: '',
  issuingUnit: '',
  awardDate: '',
  status: 'pending',
  existingAttachment: false,
  attachmentFile: null
})

const attachmentError = ref('')
const fileList = ref([])
const uploadRef = ref(null)

// -------------------- 表单验证规则 --------------------
const awardFormRules = {
  teacherId: [{ required: true, message: '请选择教师', trigger: 'change' }],
  name: [{ required: true, message: '请输入获奖名称', trigger: 'blur' }],
  level: [{ required: true, message: '请选择奖项等级', trigger: 'change' }],
  issuingUnit: [{ required: true, message: '请输入颁发单位', trigger: 'blur' }],
  awardDate: [{ required: true, message: '请选择获奖日期', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// -------------------- 网络请求 --------------------
const fetchCurrentTeacherId = async () => {
  if (isTeacher.value) {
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
}

const fetchAwardList = async () => {
  loading.value = true
  try {
    const params = {}
    if (!isTeacher.value) {
      params.teacherName = searchForm.teacherName
      params.name = searchForm.name
      params.level = searchForm.level
      params.issuingUnit = searchForm.issuingUnit
      params.status = searchForm.status
    }
    const response = await axios.post('http://localhost:8081/api/award/list', params)
    if (response.data.code === 200 && Array.isArray(response.data.data)) {
      let allAwards = response.data.data.map(item => ({
        id: item.award.id,
        teacherId: item.award.teacherId,
        teacherName: item.teacherName,
        departmentName: item.departmentName,
        name: item.award.name,
        level: item.award.level,
        issuingUnit: item.award.issuingUnit,
        awardDate: item.award.awardDate,
        status: item.award.status,
        hasAttachment: item.hasAttachment || false
      }))
      if (isTeacher.value && currentTeacherId.value) {
        awardList.value = allAwards.filter(a => a.teacherId === currentTeacherId.value)
      } else {
        awardList.value = allAwards
      }
    } else {
      awardList.value = []
      ElMessage.error(response.data.msg || '获取列表失败')
    }
  } catch (error) {
    console.error('获取列表错误', error)
    ElMessage.error('获取获奖列表失败')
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
const handleSearch = () => fetchAwardList()
const resetSearch = () => {
  Object.keys(searchForm).forEach(k => searchForm[k] = '')
  fetchAwardList()
}

// -------------------- 表单操作 --------------------
const resetAwardForm = () => {
  if (awardFormRef.value) awardFormRef.value.resetFields()
  awardForm.id = null
  awardForm.teacherId = ''
  awardForm.name = ''
  awardForm.level = ''
  awardForm.issuingUnit = ''
  awardForm.awardDate = ''
  awardForm.status = 'pending'
  awardForm.existingAttachment = false
  awardForm.attachmentFile = null
  fileList.value = []
  attachmentError.value = ''
}

const handleAddAward = () => {
  dialogType.value = 'add'
  resetAwardForm()
  if (isTeacher.value && currentTeacherId.value) {
    awardForm.teacherId = currentTeacherId.value
  }
  dialogVisible.value = true
}

const handleEditAward = (row) => {
  dialogType.value = 'edit'
  awardForm.id = row.id
  awardForm.teacherId = row.teacherId
  awardForm.name = row.name
  awardForm.level = row.level
  awardForm.issuingUnit = row.issuingUnit
  awardForm.awardDate = row.awardDate
  awardForm.status = row.status
  awardForm.existingAttachment = row.hasAttachment
  awardForm.attachmentFile = null
  fileList.value = []
  attachmentError.value = ''
  dialogVisible.value = true
}

// -------------------- 文件上传 --------------------
const handleFileChange = (file) => {
  attachmentError.value = ''
  if (!file.raw) {
    attachmentError.value = '文件无效或类型不支持'
    return
  }
  awardForm.attachmentFile = file.raw
  fileList.value = [file]
  awardFormRef.value?.clearValidate()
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
  awardForm.attachmentFile = null
  fileList.value = []
  attachmentError.value = ''
  awardFormRef.value?.clearValidate()
}

const removeExistingAttachment = () => {
  awardForm.existingAttachment = false
  awardForm.attachmentFile = null
  fileList.value = []
  attachmentError.value = ''
  awardFormRef.value?.clearValidate()
}

const validateAttachment = () => {
  if (dialogType.value === 'add') {
    if (!awardForm.attachmentFile) {
      attachmentError.value = '请上传证明材料'
      return false
    }
  } else {
    if (!awardForm.attachmentFile && !awardForm.existingAttachment) {
      attachmentError.value = '请上传证明材料'
      return false
    }
  }
  attachmentError.value = ''
  return true
}

// -------------------- 提交表单（FormData）--------------------
const submitAwardForm = async () => {
  if (!validateAttachment()) return
  try {
    await awardFormRef.value.validate()
  } catch (err) {
    ElMessage.error('请正确填写所有必填项')
    return
  }
  submitLoading.value = true
  try {
    const formData = new FormData()
    const awardData = {
      id: awardForm.id,
      teacherId: awardForm.teacherId,
      name: awardForm.name,
      level: awardForm.level,
      issuingUnit: awardForm.issuingUnit,
      awardDate: awardForm.awardDate,
      status: awardForm.status
    }
    formData.append('award', new Blob([JSON.stringify(awardData)], { type: 'application/json' }))
    if (isFile(awardForm.attachmentFile)) {
      formData.append('file', awardForm.attachmentFile)
    } else if (dialogType.value === 'edit' && !awardForm.existingAttachment) {
      formData.append('deleteAttachment', '1')
    }
    const url = dialogType.value === 'add' 
      ? 'http://localhost:8081/api/award/add'
      : 'http://localhost:8081/api/award/update'
    const response = await axios.post(url, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (response.data.code === 200) {
      ElMessage.success(dialogType.value === 'add' ? '添加获奖成功' : '编辑获奖成功')
      dialogVisible.value = false
      fetchAwardList()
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

// -------------------- 删除获奖 --------------------
const handleDeleteAward = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除获奖 "${row.name}"？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const params = new URLSearchParams()
    params.append('id', row.id)
    const response = await axios.post('http://localhost:8081/api/award/delete', params)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      fetchAwardList()
    } else {
      ElMessage.error(response.data.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

// 下载附件 URL
const downloadUrl = (awardId) => `http://localhost:8081/api/award/attachment/${awardId}`

// -------------------- 初始化 --------------------
onMounted(async () => {
  if (isTeacher.value) await fetchCurrentTeacherId()
  await fetchAwardList()
  if (!isTeacher.value) await fetchTeacherOptions()
})
</script>

<style scoped>
.award-management-container { padding: 20px; }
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