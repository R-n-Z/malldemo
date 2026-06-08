<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stats-card">
        <div class="stats-icon-wrapper icon-blue">
          <svg-icon icon-class="order" class="stats-icon"></svg-icon>
        </div>
        <div class="stats-info">
          <div class="stats-label">今日订单总数</div>
          <div class="stats-value">200</div>
          <div class="stats-trend trend-up">
            <span class="trend-arrow">↑</span> 12%
            <span class="trend-compare">vs 昨日</span>
          </div>
        </div>
      </div>

      <div class="stats-card">
        <div class="stats-icon-wrapper icon-green">
          <svg-icon icon-class="money" class="stats-icon"></svg-icon>
        </div>
        <div class="stats-info">
          <div class="stats-label">今日销售总额</div>
          <div class="stats-value">¥5,000</div>
          <div class="stats-trend trend-up">
            <span class="trend-arrow">↑</span> 8.5%
            <span class="trend-compare">vs 昨日</span>
          </div>
        </div>
      </div>

      <div class="stats-card">
        <div class="stats-icon-wrapper icon-orange">
          <svg-icon icon-class="money" class="stats-icon"></svg-icon>
        </div>
        <div class="stats-info">
          <div class="stats-label">昨日销售总额</div>
          <div class="stats-value">¥4,600</div>
          <div class="stats-trend trend-down">
            <span class="trend-arrow">↓</span> 3.2%
            <span class="trend-compare">vs 前日</span>
          </div>
        </div>
      </div>

      <div class="stats-card">
        <div class="stats-icon-wrapper icon-purple">
          <svg-icon icon-class="user" class="stats-icon"></svg-icon>
        </div>
        <div class="stats-info">
          <div class="stats-label">今日新增用户</div>
          <div class="stats-value">86</div>
          <div class="stats-trend trend-up">
            <span class="trend-arrow">↑</span> 22%
            <span class="trend-compare">vs 昨日</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 待处理事务 + 概览 -->
    <div class="main-grid">
      <!-- 待处理事务 -->
      <div class="panel panel-tasks">
        <div class="panel-header">
          <h3 class="panel-title">待处理事务</h3>
        </div>
        <div class="task-list">
          <div class="task-item">
            <div class="task-left">
              <span class="task-dot dot-danger"></span>
              <span class="task-name">待付款订单</span>
            </div>
            <span class="task-count">10</span>
          </div>
          <div class="task-item">
            <div class="task-left">
              <span class="task-dot dot-warning"></span>
              <span class="task-name">待发货订单</span>
            </div>
            <span class="task-count">10</span>
          </div>
          <div class="task-item">
            <div class="task-left">
              <span class="task-dot dot-success"></span>
              <span class="task-name">已完成订单</span>
            </div>
            <span class="task-count">10</span>
          </div>
          <div class="task-item">
            <div class="task-left">
              <span class="task-dot dot-info"></span>
              <span class="task-name">待确认收货</span>
            </div>
            <span class="task-count">10</span>
          </div>
          <div class="task-item">
            <div class="task-left">
              <span class="task-dot dot-danger"></span>
              <span class="task-name">待处理退款</span>
            </div>
            <span class="task-count">10</span>
          </div>
          <div class="task-item">
            <div class="task-left">
              <span class="task-dot dot-warning"></span>
              <span class="task-name">待处理退货</span>
            </div>
            <span class="task-count">10</span>
          </div>
          <div class="task-item">
            <div class="task-left">
              <span class="task-dot dot-info"></span>
              <span class="task-name">新缺货登记</span>
            </div>
            <span class="task-count">10</span>
          </div>
          <div class="task-item">
            <div class="task-left">
              <span class="task-dot dot-warning"></span>
              <span class="task-name">广告位到期</span>
            </div>
            <span class="task-count">10</span>
          </div>
          <div class="task-item">
            <div class="task-left">
              <span class="task-dot dot-success"></span>
              <span class="task-name">已发货订单</span>
            </div>
            <span class="task-count">10</span>
          </div>
        </div>
      </div>

      <!-- 商品总览 -->
      <div class="panel panel-overview">
        <div class="panel-header">
          <h3 class="panel-title">商品总览</h3>
        </div>
        <div class="overview-grid">
          <div class="overview-item">
            <div class="overview-number color-danger">100</div>
            <div class="overview-label">已下架</div>
          </div>
          <div class="overview-item">
            <div class="overview-number color-success">400</div>
            <div class="overview-label">已上架</div>
          </div>
          <div class="overview-item">
            <div class="overview-number color-warning">50</div>
            <div class="overview-label">库存紧张</div>
          </div>
          <div class="overview-item">
            <div class="overview-number color-main">500</div>
            <div class="overview-label">全部商品</div>
          </div>
        </div>
      </div>

      <!-- 用户总览 -->
      <div class="panel panel-overview">
        <div class="panel-header">
          <h3 class="panel-title">用户总览</h3>
        </div>
        <div class="overview-grid">
          <div class="overview-item">
            <div class="overview-number color-main">100</div>
            <div class="overview-label">今日新增</div>
          </div>
          <div class="overview-item">
            <div class="overview-number color-success">200</div>
            <div class="overview-label">昨日新增</div>
          </div>
          <div class="overview-item">
            <div class="overview-number color-warning">1,000</div>
            <div class="overview-label">本月新增</div>
          </div>
          <div class="overview-item">
            <div class="overview-number color-main">5,000</div>
            <div class="overview-label">会员总数</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 订单统计 -->
    <div class="panel panel-chart">
      <div class="panel-header">
        <h3 class="panel-title">订单统计</h3>
        <el-date-picker
          style="width: 260px"
          size="small"
          v-model="orderCountDate"
          type="daterange"
          align="right"
          unlink-panels
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleDateChange"
          :picker-options="pickerOptions">
        </el-date-picker>
      </div>
      <div class="chart-wrapper">
        <div class="chart-metrics">
          <div class="metric-item">
            <div class="metric-label">本月订单总数</div>
            <div class="metric-value">10,000</div>
            <div class="metric-trend trend-up">+10% <span class="trend-compare">同比上月</span></div>
          </div>
          <div class="metric-item">
            <div class="metric-label">本周订单总数</div>
            <div class="metric-value">1,000</div>
            <div class="metric-trend trend-down">-10% <span class="trend-compare">同比上周</span></div>
          </div>
          <div class="metric-item">
            <div class="metric-label">本月销售总额</div>
            <div class="metric-value">¥100,000</div>
            <div class="metric-trend trend-up">+10% <span class="trend-compare">同比上月</span></div>
          </div>
          <div class="metric-item">
            <div class="metric-label">本周销售总额</div>
            <div class="metric-value">¥50,000</div>
            <div class="metric-trend trend-down">-10% <span class="trend-compare">同比上周</span></div>
          </div>
        </div>
        <div class="chart-main">
          <ve-line
            :data="chartData"
            :legend-visible="false"
            :loading="loading"
            :data-empty="dataEmpty"
            :settings="chartSettings"></ve-line>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
  import {str2Date} from '@/utils/date';
  const DATA_FROM_BACKEND = {
    columns: ['date', 'orderCount','orderAmount'],
    rows: [
      {date: '2018-11-01', orderCount: 10, orderAmount: 1093},
      {date: '2018-11-02', orderCount: 20, orderAmount: 2230},
      {date: '2018-11-03', orderCount: 33, orderAmount: 3623},
      {date: '2018-11-04', orderCount: 50, orderAmount: 6423},
      {date: '2018-11-05', orderCount: 80, orderAmount: 8492},
      {date: '2018-11-06', orderCount: 60, orderAmount: 6293},
      {date: '2018-11-07', orderCount: 20, orderAmount: 2293},
      {date: '2018-11-08', orderCount: 60, orderAmount: 6293},
      {date: '2018-11-09', orderCount: 50, orderAmount: 5293},
      {date: '2018-11-10', orderCount: 30, orderAmount: 3293},
      {date: '2018-11-11', orderCount: 20, orderAmount: 2293},
      {date: '2018-11-12', orderCount: 80, orderAmount: 8293},
      {date: '2018-11-13', orderCount: 100, orderAmount: 10293},
      {date: '2018-11-14', orderCount: 10, orderAmount: 1293},
      {date: '2018-11-15', orderCount: 40, orderAmount: 4293}
    ]
  };
  export default {
    name: 'home',
    data() {
      return {
        pickerOptions: {
          shortcuts: [{
            text: '最近一周',
            onClick(picker) {
              let start = new Date(2018,10,1);
              const end = new Date(start.getTime() + 1000 * 60 * 60 * 24 * 7);
              picker.$emit('pick', [start, end]);
            }
          }, {
            text: '最近一月',
            onClick(picker) {
              let start = new Date(2018,10,1);
              const end = new Date(start.getTime() + 1000 * 60 * 60 * 24 * 30);
              picker.$emit('pick', [start, end]);
            }
          }]
        },
        orderCountDate: '',
        chartSettings: {
          xAxisType: 'time',
          area:true,
          axisSite: { right: ['orderAmount']},
        labelMap: {'orderCount': '订单数量', 'orderAmount': '订单金额'}},
        chartData: {
          columns: [],
          rows: []
        },
        loading: false,
        dataEmpty: false,
      }
    },
    created(){
      this.initOrderCountDate();
      this.getData();
    },
    methods:{
      handleDateChange(){
        this.getData();
      },
      initOrderCountDate(){
        let start = new Date(2018,10,1);
        const end = new Date(start.getTime() + 1000 * 60 * 60 * 24 * 7);
        this.orderCountDate=[start,end];
      },
      getData(){
        setTimeout(() => {
          this.chartData = {
            columns: ['date', 'orderCount','orderAmount'],
            rows: []
          };
          for(let i=0;i<DATA_FROM_BACKEND.rows.length;i++){
            let item=DATA_FROM_BACKEND.rows[i];
            let currDate=str2Date(item.date);
            let start=this.orderCountDate[0];
            let end=this.orderCountDate[1];
            if(currDate.getTime()>=start.getTime()&&currDate.getTime()<=end.getTime()){
              this.chartData.rows.push(item);
            }
          }
          this.dataEmpty = false;
          this.loading = false
        }, 1000)
      }
    }
  }
</script>

<style scoped>
.dashboard-container {
  padding: var(--spacing-lg);
}

/* ── 统计卡片行 ── */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-lg);
}

.stats-card {
  background: var(--color-bg-container);
  border-radius: var(--radius-base);
  padding: var(--spacing-lg);
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-base);
  cursor: pointer;
}

.stats-card:hover {
  box-shadow: var(--shadow-base);
  transform: translateY(-2px);
}

.stats-icon-wrapper {
  width: 52px;
  height: 52px;
  border-radius: var(--radius-base);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stats-icon-wrapper .stats-icon {
  width: 24px;
  height: 24px;
  color: #fff;
}

.icon-blue { background: linear-gradient(135deg, #4F8CFF, #6BA3FF); }
.icon-green { background: linear-gradient(135deg, #52C41A, #73D13D); }
.icon-orange { background: linear-gradient(135deg, #FAAD14, #FFC53D); }
.icon-purple { background: linear-gradient(135deg, #9254DE, #B37FEB); }

.stats-info {
  flex: 1;
  min-width: 0;
}

.stats-label {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin-bottom: 4px;
}

.stats-value {
  font-size: var(--font-size-xxl);
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1.3;
}

.stats-trend {
  font-size: var(--font-size-xs);
  margin-top: 4px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.trend-up { color: var(--color-success); }
.trend-down { color: var(--color-danger); }

.trend-arrow {
  font-weight: 600;
}

.trend-compare {
  color: var(--color-text-placeholder);
  margin-left: 2px;
}

/* ── 主内容网格 ── */
.main-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-lg);
}

/* ── Panel 通用 ── */
.panel {
  background: var(--color-bg-container);
  border-radius: var(--radius-base);
  box-shadow: var(--shadow-sm);
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid var(--color-border-light);
}

.panel-title {
  font-size: var(--font-size-md);
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

/* ── 待处理事务 ── */
.panel-tasks {
  grid-row: 1 / 3;
}

.task-list {
  padding: var(--spacing-sm) var(--spacing-lg) var(--spacing-md);
}

.task-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-base) 0;
  border-bottom: 1px solid var(--color-border-light);
  transition: background var(--transition-fast);
}

.task-item:last-child {
  border-bottom: none;
}

.task-item:hover {
  background: var(--color-bg-hover);
  margin: 0 calc(-1 * var(--spacing-lg));
  padding-left: var(--spacing-lg);
  padding-right: var(--spacing-lg);
  border-radius: var(--radius-sm);
}

.task-left {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.task-name {
  font-size: var(--font-size-base);
  color: var(--color-text-regular);
}

.task-count {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--color-text-primary);
  background: var(--color-bg-page);
  padding: 2px 10px;
  border-radius: var(--radius-round);
}

.task-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.dot-danger { background: var(--color-danger); }
.dot-warning { background: var(--color-warning); }
.dot-success { background: var(--color-success); }
.dot-info { background: var(--color-info); }

/* ── 概览面板 ── */
.panel-overview {
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  padding: var(--spacing-lg);
  gap: var(--spacing-md);
}

.overview-item {
  text-align: center;
}

.overview-number {
  font-size: var(--font-size-xxl);
  font-weight: 700;
  margin-bottom: 8px;
}

.overview-label {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

/* ── 订单统计面板 ── */
.panel-chart {
  margin-bottom: var(--spacing-lg);
}

.chart-wrapper {
  display: flex;
}

.chart-metrics {
  width: 220px;
  flex-shrink: 0;
  padding: var(--spacing-lg);
  border-right: 1px solid var(--color-border-light);
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

.metric-label {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.metric-value {
  font-size: var(--font-size-xxl);
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 4px 0;
}

.metric-trend {
  font-size: var(--font-size-xs);
  font-weight: 500;
}

.chart-main {
  flex: 1;
  padding: var(--spacing-md);
  min-width: 0;
}

/* ── 响应式 ── */
@media (max-width: 1400px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
  .main-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: 1fr;
  }
  .chart-wrapper {
    flex-direction: column;
  }
  .chart-metrics {
    width: 100%;
    flex-direction: row;
    flex-wrap: wrap;
    border-right: none;
    border-bottom: 1px solid var(--color-border-light);
  }
  .metric-item {
    flex: 1;
    min-width: 120px;
  }
}
</style>
