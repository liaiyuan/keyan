<template>
  <div class="project-management-container">
    <!-- 搜索区域：仅管理员和审核员可见 -->
    <el-card v-if="!isTeacher" class="search-card">
      <div class="search-header">
        <h2>科研项目管理</h2>
        <el-button type="primary" @click="handleAddProject">添加项目</el-button>
      </div>
      
      <!-- 搜索表单 -->
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="教师姓名">
          <el-input v-model="searchForm.teacherName" placeholder="请输入教师姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="所属部门">
          <el-input v-model="searchForm.department" placeholder="请输入所属部门" clearable></el-input>
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.name" placeholder="请输入项目名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="项目类型">
          <el-select v-model="searchForm.type" placeholder="请选择项目类型" clearable style="width: 120px;">
            <el-option v-for="item in projectTypeOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="经费范围">
          <el-input-number v-model="searchForm.fundingMin" placeholder="最小金额" :min="0" :precision="2" style="width: 120px;"></el-input-number>
          <span class="range-separator">-</span>
          <el-input-number v-model="searchForm.fundingMax" placeholder="最大金额" :min="0" :precision="2" style="width: 120px;"></el-input-number>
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
        <h2>我的科研项目</h2>
        <el-button type="primary" @click="handleAddProject">添加项目</el-button>
      </div>
    </el-card>

    <!-- 项目列表 -->
    <el-card class="list-card">
      <el-table 
        :data="projectList" 
        style="width: 100%" 
        v-loading="loading" 
        border
      >
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="teacherName" label="教师姓名" min-width="100" v-if="!isTeacher"></el-table-column>
        <el-table-column prop="departmentName" label="所属部门" min-width="120" v-if="!isTeacher"></el-table-column>
        <el-table-column prop="name" label="项目名称" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="type" label="项目类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getProjectTypeTag(scope.row.type)">{{ getProjectTypeText(scope.row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="funding" label="经费(万元)" width="120" align="center"></el-table-column>
        <el-table-column label="项目周期" width="200" align="center">
          <template #default="scope">
            {{ scope.row.startDate }} 至 {{ scope.row.endDate }}
          </template>
        </el-table-column>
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
            <div class="operation-buttons">
              <el-button type="primary" size="small" @click="handleEditProject(scope.row)">编辑</el-button>
              <el-button type="danger" size="small" @click="handleDeleteProject(scope.row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑项目对话框 -->
    <el-dialog 
      :title="dialogType === 'add' ? '添加科研项目' : '编辑科研项目'" 
      v-model="dialogVisible" 
      width="650px"
    >
      <el-form 
        :model="projectForm" 
        :rules="projectFormRules" 
        ref="projectFormRef" 
        label-width="100px"
      >
        <el-form-item label="教师" prop="teacherId" v-if="!isTeacher">
          <el-select v-model="projectForm.teacherId" placeholder="请选择教师" filterable style="width: 100%">
            <el-option 
              v-for="teacher in teacherOptions" 
              :key="teacher.id" 
              :label="teacher.realName + ' (' + teacher.department + ')'" 
              :value="teacher.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="项目名称" prop="name">
          <el-input v-model="projectForm.name" placeholder="请输入项目名称"></el-input>
        </el-form-item>
        <el-form-item label="项目类型" prop="type">
          <el-select v-model="projectForm.type" placeholder="请选择项目类型" style="width: 100%">
            <el-option v-for="item in projectTypeOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="经费(万元)" prop="funding">
          <el-input-number v-model="projectForm.funding" :min="0" :precision="2" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="projectForm.startDate" type="date" placeholder="选择开始日期" style="width: 100%" value-format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="projectForm.endDate" type="date" placeholder="选择结束日期" style="width: 100%" value-format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select 
            v-model="projectForm.status" 
            placeholder="请选择状态" 
            style="width: 100%"
            :disabled="isTeacher">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
          <div v-if="isTeacher" class="status-note">
            <small>注：教师提交的项目默认为待审核状态</small>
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
            <template v-if="dialogType === 'edit' && projectForm.existingAttachment && !projectForm.attachment">
              <el-link :href="downloadUrl(projectForm.id)" target="_blank">查看当前证明材料</el-link>
              <el-button type="text" @click="removeExistingAttachment" style="margin-left: 10px;">删除当前文件</el-button>
            </template>
            <!-- 已选择新文件：使用辅助方法判断是否为 File 对象 -->
            <template v-else-if="isFile(projectForm.attachment)">
              <span>已选择：{{ projectForm.attachment.name }}</span>
              <el-button type="text" @click="clearSelectedFile">重新选择</el-button>
            </template>
            <!-- 显示校验错误 -->
            <div v-if="attachmentError" class="el-form-item__error">{{ attachmentError }}</div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitProjectForm" :loading="submitLoading">确定</el-button>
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

// -------------------- 辅助方法 --------------------
const isFile = (value) => {
  // 安全判断是否为 File 对象（兼容不同环境）
  return value && typeof value === 'object' && value instanceof File
}

// -------------------- 项目类型 --------------------
const projectTypeOptions = [
  { value: 'national', label: '国家级' },
  { value: 'provincial', label: '省级' },
  { value: 'horizontal', label: '横向' }
]
const getProjectTypeText = (type) => {
  const typeMap = { national: '国家级', provincial: '省级', horizontal: '横向' }
  return typeMap[type] || type
}
const getProjectTypeTag = (type) => {
  const typeMap = { national: 'danger', provincial: 'warning', horizontal: 'info' }
  return typeMap[type] || 'info'
}

// -------------------- 项目状态 --------------------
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
  teacherName: '', department: '', name: '', type: '', fundingMin: '', fundingMax: '', status: ''
})

const projectList = ref([])
const loading = ref(false)
const teacherOptions = ref([])

// -------------------- 对话框相关 --------------------
const dialogVisible = ref(false)
const dialogType = ref('add')
const projectFormRef = ref(null)
const submitLoading = ref(false)

// -------------------- 项目表单 --------------------
const projectForm = reactive({
  id: null,
  teacherId: '',
  name: '',
  type: '',
  funding: '',
  startDate: '',
  endDate: '',
  status: 'pending',
  existingAttachment: false,
  attachment: null
})

const attachmentError = ref('')
const fileList = ref([])
const uploadRef = ref(null)

// -------------------- 表单验证规则（不含 attachment）--------------------
const projectFormRules = {
  teacherId: [{ required: true, message: '请选择教师', trigger: 'change' }],
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择项目类型', trigger: 'change' }],
  funding: [{ required: true, message: '请输入经费金额', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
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

const fetchProjectList = async () => {
  loading.value = true
  try {
    const params = {}
    if (!isTeacher.value) {
      params.teacherName = searchForm.teacherName
      params.department = searchForm.department
      params.name = searchForm.name
      params.type = searchForm.type
      params.status = searchForm.status
      if (searchForm.fundingMin) params.fundingMin = searchForm.fundingMin
      if (searchForm.fundingMax) params.fundingMax = searchForm.fundingMax
    }
    const response = await axios.post('http://localhost:8081/api/project/list', params)
    if (response.data.code === 200 && Array.isArray(response.data.data)) {
      let allProjects = response.data.data.map(item => ({
        id: item.project.id,
        teacherId: item.project.teacherId,
        teacherName: item.teacherName,
        departmentName: item.departmentName,
        name: item.project.name,
        type: item.project.type,
        funding: item.project.funding,
        startDate: item.project.startDate,
        endDate: item.project.endDate,
        status: item.project.status,
        hasAttachment: !!item.project.attachment
      }))
      if (isTeacher.value && currentTeacherId.value) {
        projectList.value = allProjects.filter(p => p.teacherId === currentTeacherId.value)
      } else {
        projectList.value = allProjects
      }
    } else {
      projectList.value = []
      ElMessage.error(response.data.msg || '获取列表失败')
    }
  } catch (error) {
    console.error('获取列表错误', error)
    ElMessage.error('获取项目列表失败')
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
const handleSearch = () => fetchProjectList()
const resetSearch = () => {
  Object.keys(searchForm).forEach(k => searchForm[k] = '')
  fetchProjectList()
}

// -------------------- 添加/编辑 表单操作 --------------------
const resetProjectForm = () => {
  if (projectFormRef.value) projectFormRef.value.resetFields()
  projectForm.id = null
  projectForm.teacherId = ''
  projectForm.name = ''
  projectForm.type = ''
  projectForm.funding = ''
  projectForm.startDate = ''
  projectForm.endDate = ''
  projectForm.status = 'pending'
  projectForm.existingAttachment = false
  projectForm.attachment = null
  fileList.value = []
  attachmentError.value = ''
}

const handleAddProject = () => {
  dialogType.value = 'add'
  resetProjectForm()
  dialogVisible.value = true
}

const handleEditProject = (row) => {
  dialogType.value = 'edit'
  projectForm.id = row.id
  projectForm.teacherId = row.teacherId
  projectForm.name = row.name
  projectForm.type = row.type
  projectForm.funding = row.funding
  projectForm.startDate = row.startDate
  projectForm.endDate = row.endDate
  projectForm.status = row.status
  projectForm.existingAttachment = row.hasAttachment
  projectForm.attachment = null
  fileList.value = []
  attachmentError.value = ''
  dialogVisible.value = true
}

// -------------------- 文件上传相关 --------------------
const handleFileChange = (file) => {
  attachmentError.value = ''
  if (!file.raw) {
    console.warn('文件无效，可能 before-upload 阻止了添加')
    attachmentError.value = '文件无效或类型不支持'
    return
  }
  projectForm.attachment = file.raw
  fileList.value = [file]
  projectFormRef.value?.clearValidate()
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

const handleExceed = () => {
  ElMessage.warning('只能上传一个证明材料，请先删除已选中的文件')
}

const clearSelectedFile = () => {
  projectForm.attachment = null
  fileList.value = []
  attachmentError.value = ''
  projectFormRef.value?.clearValidate()
}

const removeExistingAttachment = () => {
  projectForm.existingAttachment = false
  projectForm.attachment = null
  fileList.value = []
  attachmentError.value = ''
  projectFormRef.value?.clearValidate()
}

const validateAttachment = () => {
  if (dialogType.value === 'add') {
    if (!projectForm.attachment) {
      attachmentError.value = '请上传证明材料'
      return false
    }
  } else {
    if (!projectForm.attachment && !projectForm.existingAttachment) {
      attachmentError.value = '请上传证明材料'
      return false
    }
  }
  attachmentError.value = ''
  return true
}

// -------------------- 提交表单 --------------------
const submitProjectForm = async () => {
  if (!validateAttachment()) return
  try {
    await projectFormRef.value.validate()
  } catch (err) {
    ElMessage.error('请正确填写所有必填项')
    return
  }

  submitLoading.value = true
  try {
    const formData = new FormData()
    const projectData = {
      id: projectForm.id,
      teacherId: projectForm.teacherId,
      name: projectForm.name,
      type: projectForm.type,
      funding: projectForm.funding,
      startDate: projectForm.startDate,
      endDate: projectForm.endDate,
      status: projectForm.status
    }
    formData.append('project', new Blob([JSON.stringify(projectData)], { type: 'application/json' }))

    if (isFile(projectForm.attachment)) {
      formData.append('file', projectForm.attachment)
    } else if (dialogType.value === 'edit' && !projectForm.existingAttachment) {
      formData.append('deleteAttachment', '1')
    }

    const url = dialogType.value === 'add'
      ? 'http://localhost:8081/api/project/add'
      : 'http://localhost:8081/api/project/update'

    const response = await axios.post(url, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    if (response.data.code === 200) {
      ElMessage.success(dialogType.value === 'add' ? '添加项目成功' : '编辑项目成功')
      dialogVisible.value = false
      fetchProjectList()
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

// -------------------- 删除项目 --------------------
const handleDeleteProject = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除项目 "${row.name}"？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const params = new URLSearchParams()
    params.append('id', row.id)
    const response = await axios.post('http://localhost:8081/api/project/delete', params)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      fetchProjectList()
    } else {
      ElMessage.error(response.data.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

// 下载附件 URL
const downloadUrl = (projectId) => `http://localhost:8081/api/project/attachment/${projectId}`

// -------------------- 初始化 --------------------
onMounted(async () => {
  if (isTeacher.value) await fetchCurrentTeacherId()
  await fetchProjectList()
  if (!isTeacher.value) await fetchTeacherOptions()
})
</script>

<style scoped>
.project-management-container { padding: 20px; }
.search-card { margin-bottom: 20px; }
.search-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.search-form { margin-top: 15px; }
.range-separator { margin: 0 8px; }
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