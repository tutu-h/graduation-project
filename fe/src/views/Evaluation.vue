<template>
  <div class="page-wrap">
    <div class="page-header">
      <h2 class="page-title">算法对比评估</h2>
      <p class="page-subtitle">上传真实数据 → 独立训练模型 → 多方法对比</p>
    </div>

    <!-- 上传训练数据 -->
    <el-card shadow="never" style="margin-bottom:16px">
      <template #header><b>步骤1：上传训练数据</b>（正常工况CSV）</template>
      <div style="display:flex;align-items:center;gap:12px">
        <input type="file" accept=".csv" @change="onTrainFile" ref="trainInput" style="display:none" />
        <el-button @click="$refs.trainInput.click()">选择训练CSV</el-button>
        <span v-if="trainFile">{{ trainFile.name }}</span>
        <el-button type="success" @click="uploadTrain" :loading="loading1" :disabled="!trainFile">上传</el-button>
      </div>
      <div v-if="stats.trainCount>0" style="margin-top:8px;color:#67C23A">已上传 {{ stats.trainCount }} 条训练数据</div>
    </el-card>

    <!-- 上传测试数据 -->
    <el-card shadow="never" style="margin-bottom:16px">
      <template #header><b>步骤2：上传测试数据</b>（含标签CSV）</template>
      <div style="display:flex;align-items:center;gap:12px">
        <input type="file" accept=".csv" @change="onTestFile" ref="testInput" style="display:none" />
        <el-button @click="$refs.testInput.click()">选择测试CSV</el-button>
        <span v-if="testFile">{{ testFile.name }}</span>
        <el-button type="success" @click="uploadTest" :loading="loading2" :disabled="!testFile">上传</el-button>
      </div>
      <div v-if="stats.testCount>0" style="margin-top:8px">
        已上传 {{ stats.testCount }} 条（正常<span style="color:#67C23A">{{ stats.testNormal }}</span> + 异常<span style="color:#F56C6C">{{ stats.testAnomaly }}</span>）
      </div>
    </el-card>

    <!-- 运行 -->
    <el-card shadow="never" style="margin-bottom:16px">
      <template #header><b>步骤3：运行评估</b></template>
      <el-button type="primary" size="large" @click="doRun" :disabled="running || stats.trainCount<50 || stats.testCount<10">
        {{ running ? '评估中...' : '运行评估' }}
      </el-button>
      <el-button text type="danger" @click="doClear" style="margin-left:12px">清空数据</el-button>
    </el-card>

    <!-- 结果 -->
    <div v-if="showResult">
      <el-alert type="success" :title="'最佳方法：' + result.bestMethod" :description="result.bestReason" show-icon style="margin-bottom:12px" />

      <el-table :data="tableData" border size="small" style="margin-bottom:12px">
        <el-table-column prop="name" label="方法" width="150" />
        <el-table-column prop="f1" label="F1分数" />
        <el-table-column prop="precision" label="精确率" />
        <el-table-column prop="recall" label="召回率" />
        <el-table-column prop="accuracy" label="准确率" />
        <el-table-column prop="tp" label="TP" />
        <el-table-column prop="fp" label="FP" />
        <el-table-column prop="fn" label="FN" />
      </el-table>

      <el-table :data="sepData" border size="small" style="margin-bottom:12px">
        <el-table-column prop="name" label="方法" width="150" />
        <el-table-column prop="avgNormal" label="正常均分" />
        <el-table-column prop="avgAnomaly" label="异常均分" />
        <el-table-column prop="gap" label="分离度" />
      </el-table>

      <div style="font-size:12px;color:#909399;text-align:right;margin-bottom:16px">
        训练{{ result.trainSize }}条 | 测试{{ result.testSize }}条 | 耗时{{ result.evaluationTimeMs }}ms
      </div>

      <!-- 指标说明 -->
      <el-card shadow="never">
        <template #header>指标说明</template>
        <div style="font-size:13px;color:#606266;line-height:2">
          <b>F1分数</b>：精确率和召回率的调和平均，综合反映算法好坏，越高越好。<br/>
          <b>精确率(Precision)</b>：算法报警中真正异常的占比。精确率低=误报多（狼来了）。<br/>
          <b>召回率(Recall)</b>：真实异常中被算法检测出的占比。召回率低=漏报多（出事了没发现）。<br/>
          <b>准确率(Accuracy)</b>：所有判断中正确的比例。<br/>
          <b>TP(真阳)</b>：正确报警数 | <b>FP(假阳)</b>：误报数 | <b>FN(假阴)</b>：漏报数<br/>
          <b>分离度</b>：异常样本平均分 − 正常样本平均分。越大说明算法越能区分异常和正常。<br/>
          <b>最佳方法判定</b>：综合F1分数最高的方法，若F1相同则比较召回率（宁可误报不可漏报）。
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const trainFile = ref(null)
const testFile = ref(null)
const trainInput = ref(null)
const testInput = ref(null)
const loading1 = ref(false)
const loading2 = ref(false)
const running = ref(false)
const showResult = ref(false)
const result = reactive({})
const stats = reactive({ trainCount:0, testCount:0, testNormal:0, testAnomaly:0 })

const tableData = computed(() => {
  if (!result.ifResult) return []
  const fmt = v => v!=null ? (v*100).toFixed(1)+'%' : '-'
  const ir = result.ifResult||{}, rr = result.ruleResult||{}, zr = result.zScoreResult||{}
  return [
    { name:'孤立森林 IF', f1:fmt(ir.f1Score), precision:fmt(ir.precision), recall:fmt(ir.recall), accuracy:fmt(ir.accuracy), tp:ir.tp||0, fp:ir.fp||0, fn:ir.fn||0 },
    { name:'阈值规则引擎', f1:fmt(rr.f1Score), precision:fmt(rr.precision), recall:fmt(rr.recall), accuracy:fmt(rr.accuracy), tp:rr.tp||0, fp:rr.fp||0, fn:rr.fn||0 },
    { name:'Z-Score 方法', f1:fmt(zr.f1Score), precision:fmt(zr.precision), recall:fmt(zr.recall), accuracy:fmt(zr.accuracy), tp:zr.tp||0, fp:zr.fp||0, fn:zr.fn||0 },
  ]
})

const sepData = computed(() => {
  if (!result.ifResult) return []
  const ir = result.ifResult||{}, rr = result.ruleResult||{}, zr = result.zScoreResult||{}
  return [
    { name:'孤立森林 IF', avgNormal:ir.avgNormalScore?.toFixed(4), avgAnomaly:ir.avgAnomalyScore?.toFixed(4), gap: result.ifSeparation },
    { name:'阈值规则引擎', avgNormal:rr.avgNormalScore?.toFixed(4), avgAnomaly:rr.avgAnomalyScore?.toFixed(4), gap: result.ruleSeparation },
    { name:'Z-Score 方法', avgNormal:zr.avgNormalScore?.toFixed(4), avgAnomaly:zr.avgAnomalyScore?.toFixed(4), gap: result.zSeparation },
  ]
})

const loadStats = async () => {
  try { const r = await request.get('/evaluation/stats'); if(r?.data) Object.assign(stats, r.data) } catch(e){}
}

const onTrainFile = (e) => { trainFile.value = e.target.files[0] }
const onTestFile = (e) => { testFile.value = e.target.files[0] }

const uploadTrain = async () => {
  if(!trainFile.value) return
  loading1.value = true
  try {
    const fd = new FormData(); fd.append('file', trainFile.value)
    const r = await request.post('/evaluation/upload-train', fd, {headers:{'Content-Type':'multipart/form-data'}})
    ElMessage.success('训练数据: '+r.data.count+' 条')
    trainFile.value = null; loadStats()
  } catch(e){ ElMessage.error(e?.message||'失败') }
  finally { loading1.value = false }
}

const uploadTest = async () => {
  if(!testFile.value) return
  loading2.value = true
  try {
    const fd = new FormData(); fd.append('file', testFile.value)
    const r = await request.post('/evaluation/upload-test', fd, {headers:{'Content-Type':'multipart/form-data'}})
    ElMessage.success('测试数据: '+r.data.count+' 条')
    testFile.value = null; loadStats()
  } catch(e){ ElMessage.error(e?.message||'失败') }
  finally { loading2.value = false }
}

const doRun = async () => {
  running.value = true
  showResult.value = false
  try {
    const r = await request.post('/evaluation/run')
    if (r && r.data && r.data.ifResult) {
      Object.assign(result, r.data)
      showResult.value = true
      ElMessage.success('IF F1='+(r.data.ifResult.f1Score*100).toFixed(1)+'%  Rule F1='+(r.data.ruleResult.f1Score*100).toFixed(1)+'%')
    } else {
      ElMessage.error('数据异常')
    }
  } catch(e) {
    ElMessage.error(e?.message||'失败')
  }
  running.value = false
}

const doClear = async () => {
  await request.delete('/evaluation/clear')
  showResult.value = false
  Object.assign(result, {})
  loadStats()
}

onMounted(() => loadStats())
</script>
