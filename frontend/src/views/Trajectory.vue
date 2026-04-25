<template>
  <div class="trajectory">
    <el-card shadow="never">
      <template #header>
        <span class="card-title">物流轨迹查询</span>
      </template>
      
      <div class="search-form">
        <el-input
          v-model="orderNo"
          placeholder="请输入订单号"
          style="width: 300px; margin-right: 10px"
          clearable
          @keyup.enter="searchOrder"
        >
        </el-input>
        <el-button type="primary" @click="searchOrder" :loading="searching">
          查询
        </el-button>
      </div>
    </el-card>

    <el-card v-if="orderInfo" shadow="never" style="margin-top: 20px">
      <template #header>
        <div class="order-header">
          <span>订单信息</span>
          <el-tag :type="getStatusType(orderInfo.status)" effect="dark" size="large">
            {{ getStatusText(orderInfo.status) }}
          </el-tag>
        </div>
      </template>
      
      <el-descriptions :column="3" border>
        <el-descriptions-item label="订单号">{{ orderInfo.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="重量">{{ orderInfo.weight }} kg</el-descriptions-item>
        <el-descriptions-item label="总费用">
          <span class="fee">¥{{ orderInfo.totalFee }}</span>
        </el-descriptions-item>
        
        <el-descriptions-item label="寄件人">
          {{ orderInfo.senderName }} ({{ orderInfo.senderPhone }})
        </el-descriptions-item>
        <el-descriptions-item label="寄件地址" :span="2">
          {{ orderInfo.senderArea }} {{ orderInfo.senderAddress }}
        </el-descriptions-item>
        
        <el-descriptions-item label="收件人">
          {{ orderInfo.receiverName }} ({{ orderInfo.receiverPhone }})
        </el-descriptions-item>
        <el-descriptions-item label="收件地址" :span="2">
          {{ orderInfo.receiverArea }} {{ orderInfo.receiverAddress }}
        </el-descriptions-item>
        
        <el-descriptions-item label="加急">
          <el-tag :type="orderInfo.urgent ? 'warning' : 'info'">
            {{ orderInfo.urgent ? '是' : '否' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="保价">
          <el-tag :type="orderInfo.insured ? 'warning' : 'info'">
            {{ orderInfo.insured ? `是 (${orderInfo.insuredAmount}元)` : '否' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="下单时间">
          {{ formatTime(orderInfo.orderTime) }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card v-if="orderInfo" shadow="never" style="margin-top: 20px">
      <template #header>
        <span>物流轨迹</span>
      </template>
      
      <el-timeline v-if="orderInfo.trajectories && orderInfo.trajectories.length > 0">
        <el-timeline-item
          v-for="(item, index) in sortedTrajectories"
          :key="item.id"
          :timestamp="formatTime(item.time)"
          :type="getTimelineType(item.type)"
          placement="top"
        >
          <el-card>
            <h4 style="margin: 0 0 8px 0; color: #303133">
              {{ getTrajectoryText(item.type) }}
            </h4>
            <p style="margin: 0; color: #606266">{{ item.description }}</p>
            <p v-if="item.operator" style="margin: 5px 0 0; color: #909399; font-size: 12px">
              操作人：{{ item.operator }}
            </p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      
      <el-empty v-else description="暂无物流轨迹信息" />
    </el-card>

    <el-card v-if="orderInfo && orderInfo.transitNodes && orderInfo.transitNodes.length > 0" shadow="never" style="margin-top: 20px">
      <template #header>
        <span>运输节点</span>
      </template>
      
      <el-steps :active="getTransitActiveIndex()" align-center>
        <el-step
          v-for="(node, index) in orderInfo.transitNodes"
          :key="node.id"
          :title="node.siteName"
          :description="getNodeDescription(node)"
          :status="getNodeStatus(node)"
        />
      </el-steps>
    </el-card>
  </div>
</template>

<script>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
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

const nodeStatusMap = {
  'PENDING': 'wait',
  'ARRIVED': 'process',
  'DEPARTED': 'process',
  'COMPLETED': 'success'
}

export default {
  name: 'Trajectory',
  setup() {
    const orderNo = ref('')
    const orderInfo = ref(null)
    const searching = ref(false)

    const sortedTrajectories = computed(() => {
      if (!orderInfo.value || !orderInfo.value.trajectories) {
        return []
      }
      return [...orderInfo.value.trajectories].sort((a, b) => b.sequence - a.sequence)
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

    const getNodeDescription = (node) => {
      if (node.actualArrivalTime) {
        return `到达: ${formatTime(node.actualArrivalTime)}`
      }
      if (node.estimatedArrivalTime) {
        return `预计到达: ${formatTime(node.estimatedArrivalTime)}`
      }
      return ''
    }

    const getNodeStatus = (node) => {
      return nodeStatusMap[node.status] || 'wait'
    }

    const getTransitActiveIndex = () => {
      if (!orderInfo.value || !orderInfo.value.transitNodes) {
        return -1
      }
      
      const nodes = orderInfo.value.transitNodes
      for (let i = nodes.length - 1; i >= 0; i--) {
        if (nodes[i].status === 'COMPLETED' || 
            nodes[i].status === 'DEPARTED' || 
            nodes[i].status === 'ARRIVED') {
          return i
        }
      }
      return -1
    }

    const formatTime = (time) => {
      if (!time) return ''
      return new Date(time).toLocaleString('zh-CN')
    }

    const searchOrder = async () => {
      if (!orderNo.value.trim()) {
        ElMessage.warning('请输入订单号')
        return
      }
      
      searching.value = true
      orderInfo.value = null
      
      try {
        const res = await orderApi.getByNo(orderNo.value.trim())
        if (res.data.success && res.data.data) {
          orderInfo.value = res.data.data
          ElMessage.success('查询成功')
        } else {
          ElMessage.error('未找到该订单')
        }
      } catch (error) {
        ElMessage.error('查询失败')
        console.error(error)
      } finally {
        searching.value = false
      }
    }

    return {
      orderNo,
      orderInfo,
      searching,
      sortedTrajectories,
      getStatusText,
      getStatusType,
      getTrajectoryText,
      getTimelineType,
      getNodeDescription,
      getNodeStatus,
      getTransitActiveIndex,
      formatTime,
      searchOrder
    }
  }
}
</script>

<style scoped>
.trajectory {
  max-width: 1000px;
  margin: 0 auto;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.search-form {
  display: flex;
  align-items: center;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.fee {
  color: #f56c6c;
  font-weight: bold;
  font-size: 16px;
}
</style>
