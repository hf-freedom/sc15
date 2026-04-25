<template>
  <div class="order-list">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">订单列表</span>
          <el-button type="primary" @click="loadOrders" :loading="loading">
            刷新
          </el-button>
        </div>
      </template>

      <el-table :data="orders" style="width: 100%" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="220" fixed="left">
          <template #default="scope">
            <span class="order-no">{{ scope.row.orderNo }}</span>
          </template>
        </el-table-column>
        
        <el-table-column label="寄件信息" min-width="180">
          <template #default="scope">
            <div class="info-cell">
              <div class="name">{{ scope.row.senderName }}</div>
              <div class="phone">{{ scope.row.senderPhone }}</div>
              <div class="area">{{ scope.row.senderArea }} - {{ scope.row.senderAddress }}</div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="收件信息" min-width="180">
          <template #default="scope">
            <div class="info-cell">
              <div class="name">{{ scope.row.receiverName }}</div>
              <div class="phone">{{ scope.row.receiverPhone }}</div>
              <div class="area">{{ scope.row.receiverArea }} - {{ scope.row.receiverAddress }}</div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="weight" label="重量(kg)" width="100">
          <template #default="scope">
            {{ scope.row.weight }}kg
          </template>
        </el-table-column>
        
        <el-table-column prop="totalFee" label="费用(元)" width="100">
          <template #default="scope">
            <span class="fee">¥{{ scope.row.totalFee }}</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" effect="dark">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="orderTime" label="下单时间" width="170">
          <template #default="scope">
            {{ formatTime(scope.row.orderTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="viewTrajectory(scope.row)">
              轨迹
            </el-button>
            
            <el-button 
              type="success" 
              link 
              size="small"
              v-if="canPickup(scope.row)"
              @click="pickupOrder(scope.row)"
            >
              揽收
            </el-button>
            
            <el-button 
              type="success" 
              link 
              size="small"
              v-if="canSign(scope.row)"
              @click="signOrder(scope.row)"
            >
              签收
            </el-button>
            
            <el-button 
              type="warning" 
              link 
              size="small"
              v-if="canRedirect(scope.row)"
              @click="redirectOrder(scope.row)"
            >
              重派
            </el-button>
            
            <el-button 
              type="danger" 
              link 
              size="small"
              v-if="canCancel(scope.row)"
              @click="cancelOrder(scope.row)"
            >
              取消
            </el-button>
            
            <el-button 
              type="warning" 
              link 
              size="small"
              v-if="canFail(scope.row)"
              @click="showFailDialog(scope.row)"
            >
              派送失败
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="failDialogVisible"
      title="派送失败处理"
      width="500px"
    >
      <el-form :model="failForm" label-width="100px">
        <el-form-item label="失败原因">
          <el-input
            v-model="failForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入派送失败原因"
          />
        </el-form-item>
        <el-form-item label="处理方式">
          <el-radio-group v-model="failForm.action">
            <el-radio value="REDIRECT">重新派送</el-radio>
            <el-radio value="RETURN">退回</el-radio>
            <el-radio value="MANUAL">转人工处理</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="failDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmDeliveryFailed">确认</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog
      v-model="trajectoryDialogVisible"
      title="物流轨迹"
      width="600px"
    >
      <el-timeline v-if="currentOrder && currentOrder.trajectories">
        <el-timeline-item
          v-for="(item, index) in sortedTrajectories"
          :key="item.id"
          :timestamp="formatTime(item.time)"
          :type="getTimelineType(item.type)"
          placement="top"
        >
          <el-card>
            <h4>{{ getTrajectoryText(item.type) }}</h4>
            <p style="margin: 0">{{ item.description }}</p>
            <p v-if="item.location" style="margin: 5px 0 0; color: #909399; font-size: 12px">
              地点：{{ item.location }}
            </p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无物流轨迹" />
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '../api'

const statusMap = {
  'PENDING_ASSIGNMENT': { text: '待分配', type: 'info' },
  'WAITING_FOR_PICKUP': { text: '待揽收', type: 'warning' },
  'PICKED_UP': { text: '已揽收', type: 'primary' },
  'IN_TRANSIT': { text: '运输中', type: 'primary' },
  'ARRIVED_AT_DESTINATION': { text: '已到达', type: 'success' },
  'WAITING_FOR_DELIVERY': { text: '待派送', type: 'warning' },
  'OUT_FOR_DELIVERY': { text: '派送中', type: 'primary' },
  'SIGNED': { text: '已签收', type: 'success' },
  'DELIVERY_FAILED': { text: '派送失败', type: 'danger' },
  'CANCELLED': { text: '已取消', type: 'info' },
  'RETURNED': { text: '已退回', type: 'info' }
}

const trajectoryTypeMap = {
  'ORDER_PLACED': { text: '订单已创建', type: '' },
  'COURIER_ASSIGNED': { text: '快递员已分配', type: '' },
  'WAITING_PICKUP': { text: '等待揽收', type: 'warning' },
  'PICKED_UP': { text: '已揽收', type: 'primary' },
  'IN_TRANSIT': { text: '运输中', type: 'primary' },
  'ARRIVED_AT_STATION': { text: '到达站点', type: 'success' },
  'OUT_FOR_DELIVERY': { text: '派送中', type: 'primary' },
  'SIGNED': { text: '已签收', type: 'success' },
  'DELIVERY_FAILED': { text: '派送失败', type: 'danger' },
  'CANCELLED': { text: '已取消', type: 'info' },
  'RETURNED': { text: '已退回', type: 'info' }
}

export default {
  name: 'OrderList',
  setup() {
    const router = useRouter()
    const orders = ref([])
    const loading = ref(false)
    const failDialogVisible = ref(false)
    const trajectoryDialogVisible = ref(false)
    const currentOrder = ref(null)
    const currentOrderId = ref('')

    const failForm = reactive({
      reason: '',
      action: 'REDIRECT'
    })

    const sortedTrajectories = computed(() => {
      if (!currentOrder.value || !currentOrder.value.trajectories) {
        return []
      }
      return [...currentOrder.value.trajectories].sort((a, b) => b.sequence - a.sequence)
    })

    const getStatusText = (status) => {
      return statusMap[status]?.text || status
    }

    const getStatusType = (status) => {
      return statusMap[status]?.type || 'info'
    }

    const getTrajectoryText = (type) => {
      return trajectoryTypeMap[type]?.text || type
    }

    const getTimelineType = (type) => {
      const t = trajectoryTypeMap[type]?.type
      return t || ''
    }

    const formatTime = (time) => {
      if (!time) return ''
      return new Date(time).toLocaleString('zh-CN')
    }

    const canPickup = (order) => {
      return order.status === 'WAITING_FOR_PICKUP'
    }

    const canSign = (order) => {
      return order.status === 'OUT_FOR_DELIVERY'
    }

    const canCancel = (order) => {
      return order.status === 'PENDING_ASSIGNMENT' || order.status === 'WAITING_FOR_PICKUP'
    }

    const canRedirect = (order) => {
      return order.status === 'DELIVERY_FAILED' && order.failureAction === 'REDIRECT'
    }

    const canFail = (order) => {
      return order.status === 'OUT_FOR_DELIVERY'
    }

    const loadOrders = async () => {
      loading.value = true
      try {
        const res = await orderApi.getAll()
        if (res.data.success) {
          orders.value = res.data.data
        }
      } catch (error) {
        ElMessage.error('加载订单列表失败')
        console.error(error)
      } finally {
        loading.value = false
      }
    }

    const pickupOrder = async (order) => {
      try {
        await ElMessageBox.confirm('确认揽收该订单？', '提示', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'info'
        })
        
        const res = await orderApi.pickup(order.id, order.pickupCourierId)
        if (res.data.success) {
          ElMessage.success('揽收成功')
          loadOrders()
        } else {
          ElMessage.error(res.data.message || '揽收失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('操作失败')
          console.error(error)
        }
      }
    }

    const signOrder = async (order) => {
      try {
        await ElMessageBox.confirm('确认签收该订单？', '提示', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'info'
        })
        
        const res = await orderApi.sign(order.id)
        if (res.data.success) {
          ElMessage.success('签收成功')
          loadOrders()
        } else {
          ElMessage.error(res.data.message || '签收失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('操作失败')
          console.error(error)
        }
      }
    }

    const cancelOrder = async (order) => {
      try {
        await ElMessageBox.confirm('确认取消该订单？', '提示', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const res = await orderApi.cancel(order.id)
        if (res.data.success) {
          ElMessage.success('取消成功')
          loadOrders()
        } else {
          ElMessage.error(res.data.message || '取消失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('操作失败')
          console.error(error)
        }
      }
    }

    const redirectOrder = async (order) => {
      try {
        await ElMessageBox.confirm('确认重新派送该订单？', '提示', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'info'
        })
        
        const res = await orderApi.redirect(order.id)
        if (res.data.success) {
          ElMessage.success('重新派送成功')
          loadOrders()
        } else {
          ElMessage.error(res.data.message || '操作失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('操作失败')
          console.error(error)
        }
      }
    }

    const showFailDialog = (order) => {
      currentOrderId.value = order.id
      failForm.reason = ''
      failForm.action = 'REDIRECT'
      failDialogVisible.value = true
    }

    const confirmDeliveryFailed = async () => {
      if (!failForm.reason.trim()) {
        ElMessage.warning('请输入失败原因')
        return
      }
      
      try {
        const res = await orderApi.deliveryFailed(
          currentOrderId.value,
          failForm.reason,
          failForm.action
        )
        if (res.data.success) {
          ElMessage.success('操作成功')
          failDialogVisible.value = false
          loadOrders()
        } else {
          ElMessage.error(res.data.message || '操作失败')
        }
      } catch (error) {
        ElMessage.error('操作失败')
        console.error(error)
      }
    }

    const viewTrajectory = (order) => {
      currentOrder.value = order
      trajectoryDialogVisible.value = true
    }

    onMounted(() => {
      loadOrders()
    })

    return {
      orders,
      loading,
      failDialogVisible,
      trajectoryDialogVisible,
      currentOrder,
      failForm,
      sortedTrajectories,
      getStatusText,
      getStatusType,
      getTrajectoryText,
      getTimelineType,
      formatTime,
      canPickup,
      canSign,
      canCancel,
      canRedirect,
      canFail,
      loadOrders,
      pickupOrder,
      signOrder,
      cancelOrder,
      redirectOrder,
      showFailDialog,
      confirmDeliveryFailed,
      viewTrajectory
    }
  }
}
</script>

<style scoped>
.order-list {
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

.order-no {
  font-family: monospace;
  color: #409eff;
  font-weight: bold;
}

.info-cell {
  line-height: 1.6;
}

.info-cell .name {
  font-weight: bold;
  color: #303133;
}

.info-cell .phone {
  color: #606266;
  font-size: 12px;
}

.info-cell .area {
  color: #909399;
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.fee {
  color: #f56c6c;
  font-weight: bold;
}

.dialog-footer {
  text-align: right;
}
</style>
