<template>
  <div class="score-rule-container">
    <el-card class="header-card">
      <div class="header-content">
        <h2>计算规则管理</h2>
        <!-- 管理员可见添加按钮，教师不可见 -->
        <el-button v-if="!isTeacher" type="primary" @click="handleAddRule">添加规则</el-button>
      </div>
    </el-card>

    <el-card class="rule-card">
      <el-table :data="ruleList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="type" label="规则类型" min-width="150">
          <template #default="scope">
            <el-tag :type="getRuleTypeTag(scope.row.type)">{{ getRuleTypeText(scope.row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分值" width="100" align="center">
          <template #default="scope">
            <span class="score">{{ scope.row.score }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="规则描述" min-width="250" show-overflow-tooltip></el-table-column>
        <!-- 操作列：教师可见但按钮禁用，管理员正常操作 -->
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="scope">
            <div class="operation-buttons">
              <el-button
                type="primary"
                size="small"
                :disabled="isTeacher"
                @click="handleEditRule(scope.row)"
                :title="isTeacher ? '教师无编辑权限' : ''"
              >编辑</el-button>
              <el-button
                type="danger"
                size="small"
                :disabled="isTeacher"
                @click="handleDeleteRule(scope.row)"
                :title="isTeacher ? '教师无删除权限' : ''"
              >删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑规则对话框（教师不可见，方法中已拦截） -->
    <el-dialog
      :title="dialogType === 'add' ? '添加计算规则' : '编辑计算规则'"
      v-model="dialogVisible"
      width="500px"
    >
      <el-form
        :model="ruleForm"
        :rules="ruleFormRules"
        ref="ruleFormRef"
        label-width="100px"
      >
        <el-form-item label="规则类型" prop="type">
          <el-select v-model="ruleForm.type" placeholder="请选择规则类型" style="width: 100%">
            <el-option
              v-for="(label, value) in ruleTypeOptions"
              :key="value"
              :label="label"
              :value="value"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分值" prop="score">
          <el-input-number v-model="ruleForm.score" :min="1" :max="1000" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="规则描述" prop="description">
          <el-input v-model="ruleForm.description" type="textarea" :rows="3" placeholder="请输入规则描述"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitRuleForm" :loading="submitLoading">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

// ---------- 权限判断 ----------
const userRole = computed(() => localStorage.getItem('userRole') || '')
const isTeacher = computed(() => userRole.value === 'teacher')

// ---------- 规则类型映射（与后端一致） ----------
const ruleTypeOptions = {
  // 论文类
  'paper_journal': '期刊论文',
  // 项目类
  'project_national': '国家级项目',
  'project_provincial': '省级项目',
  'project_horizontal': '横向项目',
  // 专利类
  'patent_invention': '发明专利',
  'patent_utility_model': '实用新型专利',
  // 奖项类
  'award_national': '国家级奖项',
  'award_provincial': '省级奖项'
  // 可继续扩展其他类型，保持与后端 ScoreRuleServiceImpl 中使用的 type 值一致
}

// 获取规则类型标签样式
const getRuleTypeTag = (type) => {
  if (type.includes('paper')) return 'success'
  if (type.includes('project')) return 'primary'
  if (type.includes('patent')) return 'warning'
  if (type.includes('award')) return 'danger'
  return 'info'
}

// 获取规则类型显示文本
const getRuleTypeText = (type) => {
  return ruleTypeOptions[type] || type
}

// ---------- 数据 ----------
const ruleList = ref([])
const loading = ref(false)

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add')
const ruleFormRef = ref(null)
const submitLoading = ref(false)

const ruleForm = reactive({
  id: null,
  type: '',
  score: 0,
  description: ''
})

const ruleFormRules = {
  type: [{ required: true, message: '请选择规则类型', trigger: 'change' }],
  score: [{ required: true, message: '请输入分值', trigger: 'blur' }],
  description: [{ required: true, message: '请输入规则描述', trigger: 'blur' }]
}

// ---------- API 请求 ----------
const fetchRuleList = async () => {
  loading.value = true
  try {
    const response = await axios.get('http://localhost:8081/api/score-rule/list')
    if (response.data.code === 200) {
      ruleList.value = response.data.data || []
    } else {
      ElMessage.error(response.data.msg || '获取规则列表失败')
    }
  } catch (error) {
    console.error('获取规则列表错误:', error)
    ElMessage.error('获取规则列表失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}

// ---------- 操作（权限拦截确保安全） ----------
const handleAddRule = () => {
  if (isTeacher.value) {
    ElMessage.warning('教师无权添加规则')
    return
  }
  dialogType.value = 'add'
  resetRuleForm()
  dialogVisible.value = true
}

const handleEditRule = (row) => {
  if (isTeacher.value) {
    ElMessage.warning('教师无权编辑规则')
    return
  }
  dialogType.value = 'edit'
  resetRuleForm()
  // 复制行数据到表单
  Object.keys(ruleForm).forEach(key => {
    if (key in row) ruleForm[key] = row[key]
  })
  dialogVisible.value = true
}

const handleDeleteRule = async (row) => {
  if (isTeacher.value) {
    ElMessage.warning('教师无权删除规则')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确定要删除规则 "${row.description}" 吗？`,
      '删除规则',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    const params = new URLSearchParams()
    params.append('id', row.id)
    const response = await axios.post('http://localhost:8081/api/score-rule/delete', params)
    if (response.data.code === 200) {
      ElMessage.success('删除规则成功')
      fetchRuleList()
    } else {
      ElMessage.error(response.data.msg || '删除规则失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除规则错误:', error)
      ElMessage.error('删除规则失败，请检查网络连接')
    }
  }
}

const resetRuleForm = () => {
  if (ruleFormRef.value) ruleFormRef.value.resetFields()
  ruleForm.id = null
  ruleForm.type = ''
  ruleForm.score = 0
  ruleForm.description = ''
}

const submitRuleForm = () => {
  if (isTeacher.value) {
    ElMessage.warning('教师无权修改规则')
    return
  }
  ruleFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        const url = dialogType.value === 'add'
          ? 'http://localhost:8081/api/score-rule/add'
          : 'http://localhost:8081/api/score-rule/update'
        const response = await axios.post(url, ruleForm)
        if (response.data.code === 200) {
          ElMessage.success(dialogType.value === 'add' ? '添加规则成功' : '编辑规则成功')
          dialogVisible.value = false
          fetchRuleList()
        } else {
          ElMessage.error(response.data.msg || (dialogType.value === 'add' ? '添加规则失败' : '编辑规则失败'))
        }
      } catch (error) {
        console.error(dialogType.value === 'add' ? '添加规则错误:' : '编辑规则错误:', error)
        ElMessage.error(dialogType.value === 'add' ? '添加规则失败，请检查网络连接' : '编辑规则失败，请检查网络连接')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// ---------- 生命周期 ----------
onMounted(() => {
  fetchRuleList()
})
</script>

<style scoped>
.score-rule-container {
  padding: 20px;
}
.header-card {
  margin-bottom: 20px;
}
.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.rule-card {
  margin-bottom: 20px;
}
.score {
  font-weight: bold;
  color: #F56C6C;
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