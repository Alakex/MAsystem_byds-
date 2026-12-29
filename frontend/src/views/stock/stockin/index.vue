<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="入库单号/药品名称" clearable style="width: 220px" @keyup.enter="load" />
        <el-select v-model="query.storeId" placeholder="门店" clearable style="width: 160px">
          <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="inNo" label="入库单号" width="180" />
        <el-table-column prop="drugName" label="药品名称" min-width="130" />
        <el-table-column prop="spec" label="规格" width="110" />
        <el-table-column prop="storeName" label="门店" width="120" />
        <el-table-column prop="batchNo" label="批号" width="110" />
        <el-table-column prop="quantity" label="入库数量" width="90" />
        <el-table-column prop="purchasePrice" label="入库单价" width="90" />
        <el-table-column prop="productionDate" label="生产日期" width="110" />
        <el-table-column prop="expiryDate" label="有效期至" width="110" />
        <el-table-column prop="operatorName" label="操作人" width="90" />
        <el-table-column prop="createTime" label="入库时间" width="160" />
      </el-table>

      <el-pagination
        class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size"
        @current-change="load"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { pageStockIn } from '@/api/stockIn'
import { listStore } from '@/api/store'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const stores = ref([])
const query = reactive({ page: 1, size: 10, kw: '', storeId: null })

async function load() {
  loading.value = true
  try {
    const res = await pageStockIn(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.kw = ''
  query.storeId = null
  query.page = 1
  load()
}

onMounted(async () => {
  stores.value = (await listStore()).data
  load()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
