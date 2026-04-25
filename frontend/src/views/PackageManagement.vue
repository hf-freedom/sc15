<template>
  <div class="package-management">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">包裹管理</span>
          <el-button type="primary" @click="loadData" :loading="loading">
            刷新
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单号">
          <el-input 
            v-model="searchForm.orderId" 
            placeholder="请输入订单号搜索"
            clearable
            style="width: 250px"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="包裹状态">
          <el-select 
            v-model="searchForm.status" 
            placeholder="全部状态"
            clearable
            style="width: 150px"
            @change="handleSearch"
          >
            <el-option label="待处理" value="PENDING" />
            <el-option label="已揽收" value="PICKED_UP" />
            <el-option label="运输中" value="IN_TRANSIT" />
            <el-option label="已到达" value="ARRIVED" />
            <el-option label="派送中" value="OUT_FOR_DELIVERY" />
            <el-option label="已签收" value="SIGNED" />
          </el-select>
        </el-form-item>
      </el-form>

      <el-table :data="filteredPackages" style="width: 100%" v-loading="loading" stripe>
        <el-table-column prop="packageNo" label="包裹编号" width="220" fixed="left">
          <template #default="scope">
            <span class="package-no">{{ scope.row.packageNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderId" label="所属订单" width="220">
          <template #default="scope">
            <span style="color: #409eff">{{ scope.row.orderId }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="weight" label="重量(kg)" width="100">
          <template #default="scope">
            {{ scope.row.weight }} kg
          </template>
        </el-table-column>
        <el-table-column prop="volume" label="体积(m³)" width="120">
          <template #default="scope">
            {{ scope.row.volume }} m³
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" effect="dark">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.updatedAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button 
              v-for="status in getAvailableStatuses(scope.row.status)" 
              :key="status.value"
              type="primary" 
              link 
              size="small"
              @click="handleStatusChange(scope.row, status.value)"
            >
              {{ status.label }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="6" v-for="stat in stats" :key="stat.key">
        <el-card shadow="never" :body-style="{ padding: '20px' }">
          <div>
            <div style="font-size: 14px; color: #909399; margin-bottom: 8px">{{ stat.label }}</div>
            <div :style="{ fontSize: '28px', fontWeight: 'bold', color: stat.color }">
              {{ stat.value }}
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { packageApi } from '../api'

export default {
  name: 'PackageManagement',
  setup() {
    const loading = ref(false)
    const packages = ref([])
    const searchForm = reactive({
      orderId: '',
      status: ''
    })

    const allStatuses = [
      { value: 'PENDING', label: '待处理' },
      { value: 'PICKED_UP', label: '已揽收' },
      { value: 'IN_TRANSIT', label: '运输中' },
      { value: 'ARRIVED', label: '已到达' },
      { value: 'OUT_FOR_DELIVERY', label: '派送中' },
      { value: 'SIGNED', label: '已签收' }
    ]

    const filteredPackages = computed(() => {
      let result = [...packages.value]
      
      if (searchForm.orderId) {
        result = result.filter(p => 
          p.orderId.includes(searchForm.orderId) || 
          (p.packageNo && p.packageNo.includes(searchForm.orderId))
        )
      }
      
      if (searchForm.status) {
        result = result.filter(p => p.status === searchForm.status)
      }
      
      return result
    })

    const stats = computed(() => {
      const total = packages.value.length
      const pending = packages.value.filter(p => p.status === 'PENDING').length
      const inTransit = packages.value.filter(p => 
        ['PICKED_UP', 'IN_TRANSIT', 'OUT_FOR_DELIVERY'].includes(p.status)
      ).length
      const signed = packages.value.filter(p => p.status === 'SIGNED').length

      return [
        { key: 'total', label: '总包裹数', value: total, color: '#409eff' },
        { key: 'pending', label: '待处理', value: pending, color: '#e6a23c' },
        { key: 'inTransit', label: '运输中', value: inTransit, color: '#67c23a' },
        { key: 'signed', label: '已签收', value: signed, color: '#909399' }
      ]
    })

    const getStatusType = (status) => {
      const map = {
        'PENDING': 'warning',
        'PICKED_UP': 'primary',
        'IN_TRANSIT': 'primary',
        'ARRIVED': 'success',
        'OUT_FOR_DELIVERY': 'primary',
        'SIGNED': 'success'
      }
      return map[status] || 'info'
    }

    const getStatusText = (status) => {
      const map = {
        'PENDING': '待处理',
        'PICKED_UP': '已揽收',
        'IN_TRANSIT': '运输中',
        'ARRIVED': '已到达',
        'OUT_FOR_DELIVERY': '派送中',
        'SIGNED': '已签收'
      }
      return map[status] || status
    }

    const getAvailableStatuses = (currentStatus) => {
      if (currentStatus === 'SIGNED') {
        return []
      }
      
      const order = ['PENDING', 'PICKED_UP', 'IN_TRANSIT', 'ARRIVED', 'OUT_FOR_DELIVERY', 'SIGNED']
      const currentIndex = order.indexOf(currentStatus)
      
      if (currentIndex === -1) {
        return allStatuses.filter(s => s.value !== currentStatus)
      }
      
      const nextStatuses = order.slice(currentIndex + 1)
      return allStatuses.filter(s => nextStatuses.includes(s.value))
    }

    const formatTime = (time) => {
      if (!time) return '-'
      return new Date(time).toLocaleString('zh-CN')
    }

    const loadData = async () => {
      loading.value = true
      try {
        const res = await packageApi.getAll()
        if (res.data.success) {
          packages.value = res.data.data
        }
      } catch (error) {
        ElMessage.error('加载数据失败')
        console.error(error)
      } finally {
        loading.value = false
      }
    }

    const handleSearch = () => {
      // 筛选由 computed 自动处理
    }

    const handleStatusChange = async (pkg, newStatus) => {
      try {
        const res = await packageApi.updateStatus(pkg.id, newStatus)
        if (res.data.success) {
          ElMessage.success('状态更新成功')
          loadData()
        } else {
          ElMessage.error(res.data.message || '更新失败')
        }
      } catch (error) {
        ElMessage.error('更新失败')
        console.error(error)
      }
    }

    onMounted(() => {
      loadData()
    })

    return {
      loading,
      packages,
      searchForm,
      filteredPackages,
      stats,
      getStatusType,
      getStatusText,
      getAvailableStatuses,
      formatTime,
      loadData,
      handleSearch,
      handleStatusChange
    }
  }
}
</script>

<style scoped>
.package-management {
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

.search-form {
  margin-bottom: 20px;
}

.package-no {
  font-family: monospace;
  color: #409eff;
  font-weight: bold;
}
</style>
