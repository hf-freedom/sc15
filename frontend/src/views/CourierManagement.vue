<template>
  <div class="courier-management">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">快递员管理</span>
          <el-button type="primary" @click="loadData" :loading="loading">
            刷新
          </el-button>
        </div>
      </template>

      <el-table :data="couriers" style="width: 100%" v-loading="loading" stripe>
        <el-table-column prop="name" label="姓名" width="120" fixed="left" />
        <el-table-column prop="phone" label="电话" width="140" />
        <el-table-column label="所属站点" width="150">
          <template #default="scope">
            {{ getSiteName(scope.row.siteId) }}
          </template>
        </el-table-column>
        <el-table-column label="负责区域" min-width="200">
          <template #default="scope">
            <el-tag 
              v-for="(area, index) in scope.row.assignedAreas" 
              :key="index"
              size="small"
              style="margin-right: 5px; margin-bottom: 5px"
            >
              {{ area }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="班次" width="100">
          <template #default="scope">
            <el-tag :type="getShiftType(scope.row.shift)" effect="dark" size="small">
              {{ getShiftText(scope.row.shift) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="任务情况" width="150">
          <template #default="scope">
            <el-progress 
              :percentage="getTaskPercentage(scope.row)" 
              :color="getTaskColor(scope.row)"
              :stroke-width="18"
              :text-inside="true"
            />
            <div style="margin-top: 5px; text-align: center; font-size: 12px; color: #909399">
              当前: {{ scope.row.currentTasks }} / 最大: {{ scope.row.maxTasks }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" effect="dark">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="可接受任务" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.currentTasks < scope.row.maxTasks && scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
              {{ scope.row.currentTasks < scope.row.maxTasks && scope.row.status === 'ACTIVE' ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span class="sub-title">快递员统计</span>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="总人数">{{ couriers.length }}</el-descriptions-item>
            <el-descriptions-item label="在职人数">
              <span style="color: #67c23a">{{ activeCount }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="休假人数">
              <span style="color: #e6a23c">{{ leaveCount }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="可接单人数">
              <span style="color: #409eff">{{ availableCount }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card shadow="never">
          <template #header>
            <span class="sub-title">任务分布</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="6" v-for="site in siteStats" :key="site.siteId">
              <el-card shadow="never" :body-style="{ padding: '15px' }">
                <div style="font-size: 14px; color: #909399; margin-bottom: 8px">{{ site.siteName }}</div>
                <div style="font-size: 24px; font-weight: bold; color: #409eff">
                  {{ site.totalTasks }}
                </div>
                <div style="font-size: 12px; color: #909399; margin-top: 5px">
                  当前任务数
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { courierApi, siteApi } from '../api'

export default {
  name: 'CourierManagement',
  setup() {
    const loading = ref(false)
    const couriers = ref([])
    const sites = ref([])

    const activeCount = computed(() => {
      return couriers.value.filter(c => c.status === 'ACTIVE').length
    })

    const leaveCount = computed(() => {
      return couriers.value.filter(c => c.status !== 'ACTIVE').length
    })

    const availableCount = computed(() => {
      return couriers.value.filter(c => c.currentTasks < c.maxTasks && c.status === 'ACTIVE').length
    })

    const siteStats = computed(() => {
      const siteMap = {}
      sites.value.forEach(site => {
        siteMap[site.id] = {
          siteId: site.id,
          siteName: site.name,
          totalTasks: 0
        }
      })
      couriers.value.forEach(courier => {
        if (siteMap[courier.siteId]) {
          siteMap[courier.siteId].totalTasks += courier.currentTasks
        }
      })
      return Object.values(siteMap)
    })

    const getSiteName = (siteId) => {
      const site = sites.value.find(s => s.id === siteId)
      return site ? site.name : siteId
    }

    const getShiftType = (shift) => {
      const map = {
        'MORNING': 'primary',
        'AFTERNOON': 'success',
        'EVENING': 'warning',
        'ALL_DAY': 'info'
      }
      return map[shift] || 'info'
    }

    const getShiftText = (shift) => {
      const map = {
        'MORNING': '早班',
        'AFTERNOON': '午班',
        'EVENING': '晚班',
        'ALL_DAY': '全天'
      }
      return map[shift] || shift
    }

    const getStatusType = (status) => {
      const map = {
        'ACTIVE': 'success',
        'OFF_DUTY': 'info',
        'LEAVE': 'warning'
      }
      return map[status] || 'info'
    }

    const getStatusText = (status) => {
      const map = {
        'ACTIVE': '在岗',
        'OFF_DUTY': '下班',
        'LEAVE': '休假'
      }
      return map[status] || status
    }

    const getTaskPercentage = (courier) => {
      if (courier.maxTasks === 0) return 0
      return Math.round((courier.currentTasks / courier.maxTasks) * 100)
    }

    const getTaskColor = (courier) => {
      const percentage = getTaskPercentage(courier)
      if (percentage >= 90) return '#f56c6c'
      if (percentage >= 70) return '#e6a23c'
      return '#67c23a'
    }

    const loadData = async () => {
      loading.value = true
      try {
        const [couriersRes, sitesRes] = await Promise.all([
          courierApi.getAll(),
          siteApi.getAll()
        ])
        
        if (couriersRes.data.success) {
          couriers.value = couriersRes.data.data
        }
        if (sitesRes.data.success) {
          sites.value = sitesRes.data.data
        }
      } catch (error) {
        console.error('加载数据失败:', error)
      } finally {
        loading.value = false
      }
    }

    onMounted(() => {
      loadData()
    })

    return {
      loading,
      couriers,
      sites,
      activeCount,
      leaveCount,
      availableCount,
      siteStats,
      getSiteName,
      getShiftType,
      getShiftText,
      getStatusType,
      getStatusText,
      getTaskPercentage,
      getTaskColor,
      loadData
    }
  }
}
</script>

<style scoped>
.courier-management {
  max-width: 1400px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title,
.sub-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}
</style>
