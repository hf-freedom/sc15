<template>
  <div class="site-management">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">站点管理</span>
          <el-button type="primary" @click="handleAdd">
            新增站点
          </el-button>
        </div>
      </template>

      <el-table :data="sites" style="width: 100%" v-loading="loading" stripe>
        <el-table-column prop="name" label="站点名称" min-width="180" fixed="left" />
        <el-table-column prop="code" label="站点代码" width="120" />
        <el-table-column label="覆盖区域" min-width="200">
          <template #default="scope">
            <el-tag 
              v-for="(area, index) in scope.row.coverageAreas" 
              :key="index"
              size="small"
              style="margin-right: 5px; margin-bottom: 5px"
            >
              {{ area }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上级中转中心" width="150">
          <template #default="scope">
            <span v-if="scope.row.parentHubId">
              {{ getHubName(scope.row.parentHubId) }}
            </span>
            <span v-else class="text-muted">中转中心</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" effect="dark">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑站点' : '新增站点'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="站点名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入站点名称" />
        </el-form-item>
        <el-form-item label="站点代码" prop="code">
          <el-input v-model="form.code" placeholder="请输入站点代码，如：BJ-HUB" />
        </el-form-item>
        <el-form-item label="覆盖区域" prop="coverageAreas">
          <el-select 
            v-model="form.coverageAreas" 
            multiple 
            filterable
            placeholder="请选择覆盖区域"
            style="width: 100%"
          >
            <el-option
              v-for="area in areas"
              :key="area"
              :label="area"
              :value="area"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="上级中转中心" prop="parentHubId">
          <el-select 
            v-model="form.parentHubId" 
            placeholder="不选择则为中转中心"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="hub in hubs"
              :key="hub.id"
              :label="hub.name"
              :value="hub.id"
              :disabled="isEdit && currentId === hub.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio value="ACTIVE">启用</el-radio>
            <el-radio value="INACTIVE">停用</el-radio>
            <el-radio value="MAINTENANCE">维护中</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { siteApi, commonApi } from '../api'

export default {
  name: 'SiteManagement',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const dialogVisible = ref(false)
    const isEdit = ref(false)
    const currentId = ref('')
    const formRef = ref(null)
    const sites = ref([])
    const hubs = ref([])
    const areas = ref([])

    const form = reactive({
      name: '',
      code: '',
      coverageAreas: [],
      parentHubId: '',
      status: 'ACTIVE'
    })

    const rules = {
      name: [{ required: true, message: '请输入站点名称', trigger: 'blur' }],
      code: [{ required: true, message: '请输入站点代码', trigger: 'blur' }],
      coverageAreas: [{ required: true, message: '请选择覆盖区域', trigger: 'change', type: 'array' }]
    }

    const getHubName = (hubId) => {
      const hub = hubs.value.find(h => h.id === hubId)
      return hub ? hub.name : hubId
    }

    const getStatusType = (status) => {
      const map = {
        'ACTIVE': 'success',
        'INACTIVE': 'info',
        'MAINTENANCE': 'warning'
      }
      return map[status] || 'info'
    }

    const getStatusText = (status) => {
      const map = {
        'ACTIVE': '启用',
        'INACTIVE': '停用',
        'MAINTENANCE': '维护中'
      }
      return map[status] || status
    }

    const loadData = async () => {
      loading.value = true
      try {
        const [sitesRes, hubsRes, areasRes] = await Promise.all([
          siteApi.getAll(),
          siteApi.getHubs(),
          commonApi.getAreas()
        ])
        
        if (sitesRes.data.success) {
          sites.value = sitesRes.data.data
        }
        if (hubsRes.data.success) {
          hubs.value = hubsRes.data.data
        }
        if (areasRes.data.success) {
          areas.value = areasRes.data.data
        }
      } catch (error) {
        ElMessage.error('加载数据失败')
        console.error(error)
      } finally {
        loading.value = false
      }
    }

    const resetForm = () => {
      form.name = ''
      form.code = ''
      form.coverageAreas = []
      form.parentHubId = ''
      form.status = 'ACTIVE'
      currentId.value = ''
      formRef?.value?.resetFields()
    }

    const handleAdd = () => {
      isEdit.value = false
      resetForm()
      dialogVisible.value = true
    }

    const handleEdit = (row) => {
      isEdit.value = true
      currentId.value = row.id
      form.name = row.name
      form.code = row.code
      form.coverageAreas = [...row.coverageAreas]
      form.parentHubId = row.parentHubId || ''
      form.status = row.status
      dialogVisible.value = true
    }

    const handleDelete = (row) => {
      ElMessageBox.confirm(
        `确定要删除站点「${row.name}」吗？`,
        '提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(async () => {
        try {
          const res = await siteApi.delete(row.id)
          if (res.data.success) {
            ElMessage.success('删除成功')
            loadData()
          } else {
            ElMessage.error(res.data.message || '删除失败')
          }
        } catch (error) {
          ElMessage.error('删除失败')
          console.error(error)
        }
      }).catch(() => {})
    }

    const handleSubmit = async () => {
      await formRef?.value?.validate(async (valid) => {
        if (valid) {
          submitting.value = true
          try {
            let res
            if (isEdit.value) {
              res = await siteApi.update(currentId.value, form)
            } else {
              res = await siteApi.create(form)
            }
            
            if (res.data.success) {
              ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
              dialogVisible.value = false
              loadData()
            } else {
              ElMessage.error(res.data.message || '操作失败')
            }
          } catch (error) {
            ElMessage.error('操作失败')
            console.error(error)
          } finally {
            submitting.value = false
          }
        }
      })
    }

    onMounted(() => {
      loadData()
    })

    return {
      loading,
      submitting,
      dialogVisible,
      isEdit,
      formRef,
      sites,
      hubs,
      areas,
      form,
      rules,
      getHubName,
      getStatusType,
      getStatusText,
      handleAdd,
      handleEdit,
      handleDelete,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.site-management {
  max-width: 1400px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.text-muted {
  color: #909399;
}

.dialog-footer {
  text-align: right;
}
</style>
