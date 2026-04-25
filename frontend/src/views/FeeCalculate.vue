<template>
  <div class="fee-calculate">
    <el-card shadow="never">
      <template #header>
        <span class="card-title">费用试算</span>
      </template>
      
      <el-row :gutter="40">
        <el-col :span="12">
          <el-form :model="calculateForm" label-width="120px" class="calculate-form">
            <el-form-item label="重量(kg)">
              <el-input-number 
                v-model="calculateForm.weight" 
                :min="0.1" 
                :step="0.5"
                :precision="2"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="体积(m³)">
              <el-input-number 
                v-model="calculateForm.volume" 
                :min="0" 
                :step="0.01"
                :precision="4"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="寄件区域">
              <el-select v-model="calculateForm.senderArea" placeholder="请选择寄件区域" style="width: 100%">
                <el-option
                  v-for="area in areas"
                  :key="area"
                  :label="area"
                  :value="area"
                />
              </el-select>
            </el-form-item>
            
            <el-form-item label="收件区域">
              <el-select v-model="calculateForm.receiverArea" placeholder="请选择收件区域" style="width: 100%">
                <el-option
                  v-for="area in areas"
                  :key="area"
                  :label="area"
                  :value="area"
                />
              </el-select>
            </el-form-item>
            
            <el-form-item label="加急配送">
              <el-switch v-model="calculateForm.urgent" active-text="是" inactive-text="否" />
            </el-form-item>
            
            <el-form-item label="保价服务">
              <el-switch v-model="calculateForm.insured" active-text="是" inactive-text="否" />
            </el-form-item>
            
            <el-form-item label="保价金额(元)" v-if="calculateForm.insured">
              <el-input-number 
                v-model="calculateForm.insuredAmount" 
                :min="0" 
                :step="100"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="calculateFee" :loading="calculating" style="width: 100%">
                计算费用
              </el-button>
            </el-form-item>
          </el-form>
        </el-col>
        
        <el-col :span="12">
          <div class="result-container">
            <h3>费用明细</h3>
            
            <el-table :data="feeDetails" style="width: 100%" stripe v-if="feeDetails.length > 0">
              <el-table-column prop="name" label="费用项目" />
              <el-table-column prop="value" label="金额(元)" width="150">
                <template #default="scope">
                  <span :class="{ 'total-fee': scope.row.isTotal }">
                    {{ scope.row.value }}
                  </span>
                </template>
              </el-table-column>
            </el-table>
            
            <el-empty description="请填写信息后点击计算费用" v-else />
            
            <el-divider />
            
            <div class="fee-description">
              <h4>收费标准说明</h4>
              <ul>
                <li><strong>基础运费：</strong>首重1kg 12元，续重每kg 6元</li>
                <li><strong>距离费用：</strong>同区5元，同城5元，同省10元，跨省20元</li>
                <li><strong>加急费用：</strong>基础费用的50%</li>
                <li><strong>保价费用：</strong>保价金额的0.5%，最低2元</li>
              </ul>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { feeApi, commonApi } from '../api'

export default {
  name: 'FeeCalculate',
  setup() {
    const areas = ref([])
    const calculating = ref(false)
    const result = ref(null)
    
    const calculateForm = reactive({
      weight: 1,
      volume: 0,
      senderArea: '',
      receiverArea: '',
      urgent: false,
      insured: false,
      insuredAmount: 0
    })

    const feeDetails = computed(() => {
      if (!result.value) return []
      
      const details = [
        { name: '重量费用', value: result.value.weightFee, isTotal: false },
        { name: '距离费用', value: result.value.distanceFee, isTotal: false },
        { name: '加急费用', value: result.value.urgentFee, isTotal: false },
        { name: '保价费用', value: result.value.insuredFee, isTotal: false },
        { name: '总费用', value: result.value.totalFee, isTotal: true }
      ]
      
      return details
    })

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

    const calculateFee = async () => {
      if (!calculateForm.weight || calculateForm.weight <= 0) {
        ElMessage.warning('请输入重量')
        return
      }
      
      calculating.value = true
      try {
        const res = await feeApi.calculate({
          weight: calculateForm.weight,
          volume: calculateForm.volume,
          senderArea: calculateForm.senderArea,
          receiverArea: calculateForm.receiverArea,
          urgent: calculateForm.urgent,
          insured: calculateForm.insured,
          insuredAmount: calculateForm.insuredAmount
        })
        
        if (res.data.success) {
          result.value = res.data.data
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

    onMounted(() => {
      loadAreas()
    })

    return {
      areas,
      calculating,
      calculateForm,
      feeDetails,
      calculateFee
    }
  }
}
</script>

<style scoped>
.fee-calculate {
  max-width: 1200px;
  margin: 0 auto;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.calculate-form {
  padding: 20px 0;
}

.result-container {
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
  min-height: 400px;
}

.result-container h3 {
  margin-bottom: 20px;
  color: #303133;
}

.total-fee {
  font-weight: bold;
  color: #f56c6c;
  font-size: 16px;
}

.fee-description {
  margin-top: 20px;
}

.fee-description h4 {
  color: #606266;
  margin-bottom: 10px;
}

.fee-description ul {
  list-style: none;
  padding: 0;
}

.fee-description li {
  margin: 8px 0;
  color: #909399;
  font-size: 13px;
  line-height: 1.6;
}

.fee-description li strong {
  color: #606266;
}
</style>
