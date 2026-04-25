<template>
  <div class="create-order">
    <el-card shadow="never">
      <template #header>
        <span class="card-title">新建订单</span>
      </template>
      
      <el-form ref="orderFormRef" :model="orderForm" :rules="rules" label-width="120px" class="order-form">
        <el-divider content-position="left">寄件人信息</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="寄件人姓名" prop="senderName">
              <el-input v-model="orderForm.senderName" placeholder="请输入寄件人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="寄件人电话" prop="senderPhone">
              <el-input v-model="orderForm.senderPhone" placeholder="请输入寄件人电话" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="寄件区域" prop="senderArea">
              <el-select v-model="orderForm.senderArea" placeholder="请选择寄件区域" style="width: 100%">
                <el-option
                  v-for="area in areas"
                  :key="area"
                  :label="area"
                  :value="area"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="详细地址" prop="senderAddress">
              <el-input v-model="orderForm.senderAddress" placeholder="请输入详细地址" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">收件人信息</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="收件人姓名" prop="receiverName">
              <el-input v-model="orderForm.receiverName" placeholder="请输入收件人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="收件人电话" prop="receiverPhone">
              <el-input v-model="orderForm.receiverPhone" placeholder="请输入收件人电话" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="收件区域" prop="receiverArea">
              <el-select v-model="orderForm.receiverArea" placeholder="请选择收件区域" style="width: 100%">
                <el-option
                  v-for="area in areas"
                  :key="area"
                  :label="area"
                  :value="area"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="详细地址" prop="receiverAddress">
              <el-input v-model="orderForm.receiverAddress" placeholder="请输入详细地址" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">包裹信息</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="重量(kg)" prop="weight">
              <el-input-number 
                v-model="orderForm.weight" 
                :min="0.1" 
                :step="0.5"
                :precision="2"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="体积(m³)" prop="volume">
              <el-input-number 
                v-model="orderForm.volume" 
                :min="0" 
                :step="0.01"
                :precision="4"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="物品描述">
              <el-input v-model="orderForm.description" placeholder="可选" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">增值服务</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="加急配送">
              <el-switch v-model="orderForm.urgent" active-text="是" inactive-text="否" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="保价服务">
              <el-switch v-model="orderForm.insured" active-text="是" inactive-text="否" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="保价金额(元)" v-if="orderForm.insured">
              <el-input-number 
                v-model="orderForm.insuredAmount" 
                :min="0" 
                :step="100"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider v-if="estimatedFee.totalFee > 0" content-position="left">预估费用</el-divider>
        
        <el-card v-if="estimatedFee.totalFee > 0" class="fee-card" shadow="never">
          <el-descriptions :column="3" border>
            <el-descriptions-item label="重量费用">{{ estimatedFee.weightFee }} 元</el-descriptions-item>
            <el-descriptions-item label="距离费用">{{ estimatedFee.distanceFee }} 元</el-descriptions-item>
            <el-descriptions-item label="加急费用">{{ estimatedFee.urgentFee }} 元</el-descriptions-item>
            <el-descriptions-item label="保价费用">{{ estimatedFee.insuredFee }} 元</el-descriptions-item>
            <el-descriptions-item label="总费用" :span="2">
              <span class="total-fee">{{ estimatedFee.totalFee }} 元</span>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-form-item class="form-actions">
          <el-button type="primary" @click="estimateFee" :loading="calculating">
            试算费用
          </el-button>
          <el-button type="success" @click="submitOrder" :loading="submitting">
            提交订单
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi, feeApi, commonApi } from '../api'

export default {
  name: 'CreateOrder',
  setup() {
    const orderFormRef = ref(null)
    const areas = ref([])
    const calculating = ref(false)
    const submitting = ref(false)
    
    const estimatedFee = reactive({
      weightFee: 0,
      distanceFee: 0,
      urgentFee: 0,
      insuredFee: 0,
      totalFee: 0
    })

    const orderForm = reactive({
      senderName: '',
      senderPhone: '',
      senderArea: '',
      senderAddress: '',
      receiverName: '',
      receiverPhone: '',
      receiverArea: '',
      receiverAddress: '',
      weight: 1,
      volume: 0,
      description: '',
      urgent: false,
      insured: false,
      insuredAmount: 0
    })

    const rules = {
      senderName: [{ required: true, message: '请输入寄件人姓名', trigger: 'blur' }],
      senderPhone: [{ required: true, message: '请输入寄件人电话', trigger: 'blur' }],
      senderArea: [{ required: true, message: '请选择寄件区域', trigger: 'change' }],
      senderAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
      receiverName: [{ required: true, message: '请输入收件人姓名', trigger: 'blur' }],
      receiverPhone: [{ required: true, message: '请输入收件人电话', trigger: 'blur' }],
      receiverArea: [{ required: true, message: '请选择收件区域', trigger: 'change' }],
      receiverAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
      weight: [{ required: true, message: '请输入重量', trigger: 'blur' }]
    }

    const loadAreas = async () => {
      try {
        const res = await commonApi.getAreas()
        if (res.data.success) {
          areas.value = res.data.data
        }
      } catch (error) {
        console.error('加载区域失败:', error)
      }
    }

    const estimateFee = async () => {
      if (!orderForm.weight || orderForm.weight <= 0) {
        ElMessage.warning('请输入重量')
        return
      }
      
      calculating.value = true
      try {
        const res = await feeApi.calculate({
          weight: orderForm.weight,
          volume: orderForm.volume,
          senderArea: orderForm.senderArea,
          receiverArea: orderForm.receiverArea,
          urgent: orderForm.urgent,
          insured: orderForm.insured,
          insuredAmount: orderForm.insuredAmount
        })
        
        if (res.data.success) {
          const data = res.data.data
          estimatedFee.weightFee = data.weightFee
          estimatedFee.distanceFee = data.distanceFee
          estimatedFee.urgentFee = data.urgentFee
          estimatedFee.insuredFee = data.insuredFee
          estimatedFee.totalFee = data.totalFee
          ElMessage.success('费用计算成功')
        } else {
          ElMessage.error(res.data.message || '费用计算失败')
        }
      } catch (error) {
        ElMessage.error('费用计算失败')
        console.error(error)
      } finally {
        calculating.value = false
      }
    }

    const submitOrder = async () => {
      await orderFormRef?.value?.validate(async (valid) => {
        if (valid) {
          submitting.value = true
          try {
            const res = await orderApi.create(orderForm)
            if (res.data.success) {
              await ElMessageBox.alert(
                `订单创建成功！\n订单号：${res.data.data.orderNo}\n订单状态：${res.data.data.status}`,
                '成功',
                { confirmButtonText: '确定' }
              )
              resetForm()
            } else {
              ElMessage.error(res.data.message || '订单创建失败')
            }
          } catch (error) {
            ElMessage.error('订单创建失败')
            console.error(error)
          } finally {
            submitting.value = false
          }
        }
      })
    }

    const resetForm = () => {
      orderForm.senderName = ''
      orderForm.senderPhone = ''
      orderForm.senderArea = ''
      orderForm.senderAddress = ''
      orderForm.receiverName = ''
      orderForm.receiverPhone = ''
      orderForm.receiverArea = ''
      orderForm.receiverAddress = ''
      orderForm.weight = 1
      orderForm.volume = 0
      orderForm.description = ''
      orderForm.urgent = false
      orderForm.insured = false
      orderForm.insuredAmount = 0
      
      estimatedFee.weightFee = 0
      estimatedFee.distanceFee = 0
      estimatedFee.urgentFee = 0
      estimatedFee.insuredFee = 0
      estimatedFee.totalFee = 0
      
      orderFormRef?.value?.resetFields()
    }

    onMounted(() => {
      loadAreas()
    })

    return {
      orderFormRef,
      orderForm,
      areas,
      calculating,
      submitting,
      estimatedFee,
      rules,
      estimateFee,
      submitOrder,
      resetForm
    }
  }
}
</script>

<style scoped>
.create-order {
  max-width: 900px;
  margin: 0 auto;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.order-form {
  padding: 10px 0;
}

.fee-card {
  background-color: #f5f7fa;
  margin-bottom: 20px;
}

.total-fee {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
}

.form-actions {
  margin-top: 30px;
  text-align: center;
}
</style>
