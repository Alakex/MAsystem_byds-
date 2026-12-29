<template>
  <div class="pos">
    <el-row :gutter="16">
      <!-- 左侧药品区 -->
      <el-col :span="15">
        <el-card>
          <div class="toolbar">
            <el-input v-model="drugKw" placeholder="搜索药品名称/编码" clearable style="width: 260px" @keyup.enter="loadDrugs">
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button type="primary" @click="loadDrugs">搜索</el-button>
          </div>
          <el-table :data="filteredDrugs" border stripe height="540" @row-dblclick="addToCart">
            <el-table-column prop="drugCode" label="编码" width="100" />
            <el-table-column prop="drugName" label="药品名称" min-width="130" />
            <el-table-column prop="spec" label="规格" width="110" />
            <el-table-column prop="salePrice" label="售价" width="80" />
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="addToCart(row)">加入</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 右侧购物车 -->
      <el-col :span="9">
        <el-card>
          <div class="cart-title">购物车</div>
          <el-form label-width="70px" size="small">
            <el-row :gutter="8">
              <el-col :span="12">
                <el-form-item label="门店">
                  <el-select v-model="saleForm.storeId" style="width: 100%">
                    <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="会员">
                  <el-select v-model="saleForm.memberId" clearable filterable style="width: 100%">
                    <el-option v-for="m in members" :key="m.id" :label="m.name + '（' + m.memberNo + '）'" :value="m.id" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="支付方式">
              <el-radio-group v-model="saleForm.paymentMethod">
                <el-radio label="现金">现金</el-radio>
                <el-radio label="微信">微信</el-radio>
                <el-radio label="支付宝">支付宝</el-radio>
                <el-radio label="银行卡">银行卡</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-form>

          <el-table :data="cart" border size="small" height="300">
            <el-table-column prop="drugName" label="药品" min-width="110" />
            <el-table-column label="单价" width="70">
              <template #default="{ row }">{{ row.salePrice }}</template>
            </el-table-column>
            <el-table-column label="数量" width="110">
              <template #default="{ row }">
                <el-input-number v-model="row.quantity" :min="1" size="small" @change="calc" />
              </template>
            </el-table-column>
            <el-table-column label="小计" width="80">
              <template #default="{ row }">{{ row.amount.toFixed(2) }}</template>
            </el-table-column>
            <el-table-column label="" width="50">
              <template #default="{ $index }">
                <el-button size="small" type="danger" text @click="cart.splice($index, 1); calc()">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="summary">
            <div class="row"><span>商品件数</span><span>{{ totalCount }}</span></div>
            <div class="row"><span>应收金额</span><span>￥{{ totalAmount.toFixed(2) }}</span></div>
            <div class="row big"><span>合计</span><span class="amount">￥{{ totalAmount.toFixed(2) }}</span></div>
          </div>
          <el-button type="danger" size="large" class="pay-btn" :loading="paying" @click="checkout">收 银 结 算</el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listDrug } from '@/api/drug'
import { listStore } from '@/api/store'
import { listMember } from '@/api/member'
import { createSale } from '@/api/sale'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const drugs = ref([])
const drugKw = ref('')
const stores = ref([])
const members = ref([])
const cart = ref([])
const paying = ref(false)
const saleForm = reactive({ storeId: null, memberId: null, paymentMethod: '微信' })

const filteredDrugs = computed(() => {
  if (!drugKw.value) return drugs.value
  return drugs.value.filter((d) => d.drugName.includes(drugKw.value) || d.drugCode.includes(drugKw.value))
})

const totalCount = computed(() => cart.value.reduce((s, i) => s + i.quantity, 0))
const totalAmount = computed(() => cart.value.reduce((s, i) => s + i.amount, 0))

function calc() {
  cart.value.forEach((i) => {
    i.amount = (i.salePrice || 0) * i.quantity
  })
}

async function loadDrugs() {
  drugs.value = (await listDrug({ kw: drugKw.value })).data
}

function addToCart(row) {
  const exist = cart.value.find((i) => i.drugId === row.id)
  if (exist) {
    exist.quantity += 1
    exist.amount = exist.salePrice * exist.quantity
  } else {
    cart.value.push({ drugId: row.id, drugName: row.drugName, salePrice: row.salePrice, quantity: 1, amount: row.salePrice })
  }
}

async function checkout() {
  if (cart.value.length === 0) {
    ElMessage.warning('请先添加商品')
    return
  }
  if (!saleForm.storeId) {
    ElMessage.warning('请选择门店')
    return
  }
  paying.value = true
  try {
    await createSale({
      storeId: saleForm.storeId,
      memberId: saleForm.memberId || null,
      paymentMethod: saleForm.paymentMethod,
      items: cart.value.map((i) => ({ drugId: i.drugId, quantity: i.quantity }))
    })
    ElMessage.success('结算成功，实收 ￥' + totalAmount.value.toFixed(2))
    cart.value = []
  } finally {
    paying.value = false
  }
}

onMounted(async () => {
  stores.value = (await listStore()).data
  members.value = (await listMember()).data
  await loadDrugs()
  saleForm.storeId = userStore.userInfo.storeId || (stores.value[0] && stores.value[0].id)
})
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
}
.cart-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 12px;
}
.summary {
  margin-top: 12px;
  border-top: 1px dashed #dcdfe6;
  padding-top: 12px;
}
.summary .row {
  display: flex;
  justify-content: space-between;
  padding: 4px 0;
  color: #606266;
}
.summary .big {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}
.summary .amount {
  color: #f56c6c;
  font-size: 22px;
}
.pay-btn {
  width: 100%;
  margin-top: 14px;
}
</style>
