const user2 = requireAuth();
document.getElementById('logoutBtn').addEventListener('click', logout);

let reasonChart;
let negativePage = 0;
const negativePageSize = 8;
let currentNegativeRows = [];

async function loadDates() {
  const dates = await apiGet('/dashboard/dates');
  const dateSelect = document.getElementById('dateSelect');
  const queryDate = getQueryParam('date');
  dateSelect.innerHTML = dates.map(d => `<option value="${d}">${d}</option>`).join('');
  if (queryDate && dates.includes(queryDate)) {
    dateSelect.value = queryDate;
  } else if (dates.includes('2026-03-28')) {
    dateSelect.value = '2026-03-28';
  }
}

function renderReasonCards(reasonCards) {
  const box = document.getElementById('reasonCards');
  if (!reasonCards.length) {
    box.innerHTML = '<div class="muted">当日无明显负面原因。</div>';
    return;
  }
  box.innerHTML = reasonCards.map(item => `
    <div class="reason-card">
      <div class="reason-name">${item.reason}</div>
      <div class="reason-meta">出现次数：${item.count}　占负面评论比例：${item.percentage}</div>
      <div class="muted">示例：${safeText(item.sampleComment)}</div>
    </div>
  `).join('');
}

function renderShopRanking(list) {
  const box = document.getElementById('shopRanking');
  if (!list.length) {
    box.innerHTML = '<div class="muted">当日无高风险商家。</div>';
    return;
  }
  box.innerHTML = list.map(item => `
    <div class="shop-item">
      <strong>${item.shopName}</strong>
      <div>负面评论数：${item.negativeCount} / 总评论数：${item.totalCount}</div>
      <div>负面占比：${item.negativeRatio}%　主要原因：${item.mainReason}</div>
    </div>
  `).join('');
}

function renderSuggestions(list) {
  const box = document.getElementById('suggestionList');
  box.innerHTML = list.map(i => `<li>${i}</li>`).join('');
}

function renderNegativePage(page) {
  negativePage = page;
  const totalPages = Math.max(Math.ceil(currentNegativeRows.length / negativePageSize), 1);
  const from = page * negativePageSize;
  const pageData = currentNegativeRows.slice(from, from + negativePageSize);

  document.getElementById('negativeBody').innerHTML = pageData.map(r => `
    <tr>
      <td>${r.shopName}</td>
      <td>${r.district}</td>
      <td>${r.rating}</td>
      <td>${r.deliveryMinutes} 分钟</td>
      <td>${r.reviewText}</td>
      <td>${(r.reasonTags || []).join('、')}</td>
    </tr>
  `).join('');

  document.getElementById('negPageInfo').textContent = `第 ${page + 1} / ${totalPages} 页，共 ${currentNegativeRows.length} 条`;
  document.getElementById('negPrev').disabled = page <= 0;
  document.getElementById('negNext').disabled = page >= totalPages - 1;
}

async function loadDailyInsight() {
  const date = document.getElementById('dateSelect').value;
  const data = await apiGet('/dashboard/daily-insight?date=' + encodeURIComponent(date));

  document.getElementById('currentNegativeCount').textContent = data.negativeReviewsCount;
  document.getElementById('currentNegativeRatio').textContent = '负面占比：' + data.negativeRatio + '%';
  document.getElementById('previousNegativeCount').textContent = data.compare.previousNegativeCount;
  document.getElementById('previousNegativeRatio').textContent = '前一日占比：' + data.compare.previousNegativeRatio + '%';
  document.getElementById('averageDailyNegative').textContent = data.compare.averageDailyNegative;
  document.getElementById('trendDirection').textContent = '趋势：' + data.compare.trendDirection;
  document.getElementById('focusShop').textContent = data.focusShop ? data.focusShop.shopName : '暂无';
  document.getElementById('focusShopRatio').textContent = data.focusShop ? ('主要原因：' + data.focusShop.mainReason + ' / 占比 ' + data.focusShop.negativeRatio + '%') : '主要原因：-';

  renderReasonCards(data.reasonCards || []);
  renderShopRanking(data.shopRiskRanking || []);
  renderSuggestions(data.suggestions || []);

  currentNegativeRows = data.negativeReviews || [];
  renderNegativePage(0);

  reasonChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['46%', '70%'],
      data: (data.reasonCards || []).map(i => ({ name: i.reason, value: i.count })),
      label: { formatter: '{b}\n{d}%' }
    }]
  });
}

function bindDayEvents() {
  document.getElementById('loadDateBtn').addEventListener('click', loadDailyInsight);
  document.getElementById('negPrev').addEventListener('click', () => {
    if (negativePage > 0) renderNegativePage(negativePage - 1);
  });
  document.getElementById('negNext').addEventListener('click', () => {
    const totalPages = Math.ceil(currentNegativeRows.length / negativePageSize);
    if (negativePage < totalPages - 1) renderNegativePage(negativePage + 1);
  });
}

async function initDay() {
  reasonChart = echarts.init(document.getElementById('reasonChart'));
  bindDayEvents();
  await loadDates();
  await loadDailyInsight();
  window.addEventListener('resize', () => reasonChart.resize());
}
initDay();
