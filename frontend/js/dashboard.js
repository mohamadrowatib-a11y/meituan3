const user = requireAuth();
if (user) {
  document.getElementById('welcomeUser').textContent = user.displayName + ' / ' + user.role;
}
document.getElementById('logoutBtn').addEventListener('click', logout);

let pieChart;
let keywordChart;
let trendChart;
let currentPage = 0;
const pageSize = 10;

async function loadSummary() {
  const data = await apiGet('/dashboard/summary');
  document.getElementById('total').textContent = data.total;
  document.getElementById('positive').textContent = data.positive;
  document.getElementById('negative').textContent = data.negative;
  document.getElementById('warning').textContent = '预警等级：' + data.warningLevel;
  document.getElementById('topRiskShop').textContent = data.topRiskShop;
  document.getElementById('negativeRatio').textContent = '风险商家负面占比：' + data.topRiskShopNegativeRatio + '%';

  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['48%', '72%'],
      label: { formatter: '{b}\n{d}%' },
      data: [
        { value: data.positive, name: '积极' },
        { value: data.neutral, name: '中性' },
        { value: data.negative, name: '消极' }
      ]
    }]
  });
}

async function loadKeywords() {
  const list = await apiGet('/dashboard/keywords');
  keywordChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 60 },
    xAxis: { type: 'category', data: list.map(i => i.keyword), axisLabel: { rotate: 20, interval: 0 } },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: list.map(i => i.count), barMaxWidth: 46 }]
  });
}

async function loadTrends() {
  const trends = await apiGet('/dashboard/trends');
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 0 },
    grid: { left: 50, right: 20, top: 40, bottom: 40 },
    xAxis: { type: 'category', data: trends.map(i => i.date) },
    yAxis: { type: 'value' },
    series: [
      { name: '积极', type: 'line', smooth: true, data: trends.map(i => i.positive) },
      { name: '中性', type: 'line', smooth: true, data: trends.map(i => i.neutral) },
      { name: '消极', type: 'line', smooth: true, data: trends.map(i => i.negative) }
    ]
  });

  trendChart.off('click');
  trendChart.on('click', (params) => {
    const date = trends[params.dataIndex]?.date;
    if (date) {
      window.location.href = 'day.html?date=' + encodeURIComponent(date);
    }
  });
}

async function loadFilters() {
  const [districts, shops] = await Promise.all([
    apiGet('/districts'),
    apiGet('/shops')
  ]);

  const districtSelect = document.getElementById('districtFilter');
  districtSelect.innerHTML = '<option value="">全部区域</option>' +
    districts.map(i => `<option value="${i}">${i}</option>`).join('');

  const shopSelect = document.getElementById('shopFilter');
  shopSelect.innerHTML = '<option value="">全部商家</option>' +
    shops.map(i => `<option value="${i}">${i}</option>`).join('');
}

async function loadReviewPage(page = 0) {
  currentPage = page;
  const sentiment = document.getElementById('sentimentFilter').value;
  const district = document.getElementById('districtFilter').value;
  const shop = document.getElementById('shopFilter').value;

  const params = new URLSearchParams({
    page: String(page),
    size: String(pageSize)
  });
  if (sentiment) params.set('sentiment', sentiment);
  if (district) params.set('district', district);
  if (shop) params.set('shop', shop);

  const data = await apiGet('/reviews?' + params.toString());
  const body = document.getElementById('reviewBody');
  body.innerHTML = data.records.map(r => `
    <tr>
      <td>${r.id}</td>
      <td>${safeText(r.shopName)}</td>
      <td>${safeText(r.district)}</td>
      <td>${safeText(r.orderDate)}</td>
      <td>${r.rating}</td>
      <td>${r.deliveryMinutes} 分钟</td>
      <td>${safeText(r.reviewText)}</td>
      <td>${getSentimentPill(r.sentiment, r.sentimentScore)}</td>
    </tr>
  `).join('');

  document.getElementById('pageInfo').textContent = `第 ${data.page + 1} / ${Math.max(data.totalPages, 1)} 页，共 ${data.total} 条`;
  document.getElementById('prevPage').disabled = data.page <= 0;
  document.getElementById('nextPage').disabled = data.page >= data.totalPages - 1 || data.totalPages === 0;
}

async function handleAnalyze() {
  const text = document.getElementById('text').value.trim();
  const rating = Number(document.getElementById('rating').value);
  const deliveryMinutes = Number(document.getElementById('deliveryMinutes').value);

  const result = await apiPost('/analyze', { text, rating, deliveryMinutes });
  let cls = 'neu';
  if (result.sentiment === '积极') cls = 'pos';
  if (result.sentiment === '消极') cls = 'neg';

  document.getElementById('analyzeResult').innerHTML = `
    <div class="result-title">分析结果</div>
    <div class="result-item">情感标签：<span class="pill ${cls}">${result.sentiment}</span></div>
    <div class="result-item">分值：<strong>${result.score}</strong></div>
    <div class="result-item">原因：${(result.reasons || []).join('、') || '未识别到明确原因'}</div>
    <div class="result-item">建议：${result.advice}</div>
  `;
}

function bindEvents() {
  document.getElementById('sentimentFilter').addEventListener('change', () => loadReviewPage(0));
  document.getElementById('districtFilter').addEventListener('change', () => loadReviewPage(0));
  document.getElementById('shopFilter').addEventListener('change', () => loadReviewPage(0));
  document.getElementById('resetBtn').addEventListener('click', () => {
    document.getElementById('sentimentFilter').value = '';
    document.getElementById('districtFilter').value = '';
    document.getElementById('shopFilter').value = '';
    loadReviewPage(0);
  });
  document.getElementById('prevPage').addEventListener('click', () => {
    if (currentPage > 0) loadReviewPage(currentPage - 1);
  });
  document.getElementById('nextPage').addEventListener('click', () => loadReviewPage(currentPage + 1));
  document.getElementById('analyzeBtn').addEventListener('click', handleAnalyze);
}

async function init() {
  pieChart = echarts.init(document.getElementById('pieChart'));
  keywordChart = echarts.init(document.getElementById('keywordChart'));
  trendChart = echarts.init(document.getElementById('trendChart'));

  bindEvents();
  await loadSummary();
  await loadKeywords();
  await loadTrends();
  await loadFilters();
  await loadReviewPage(0);

  window.addEventListener('resize', () => {
    pieChart.resize();
    keywordChart.resize();
    trendChart.resize();
  });
}
init();
