const http = require('http');

const PORT = process.env.PORT || 3003;
const HOST = process.env.HOST || 'localhost';
const TOTAL_REQUESTS = 120;
const CONCURRENCY = 10;

function generateMockToken() {
  // Mock JWT header payload encoding for test
  const header = Buffer.from(JSON.stringify({ alg: 'HS256', typ: 'JWT' })).toString('base64url');
  const payload = Buffer.from(JSON.stringify({ sub: 'usr_loadtest_user', phone_number: '+6281234567890' })).toString('base64url');
  const signature = 'mock_signature_hash';
  return `${header}.${payload}.${signature}`;
}

const mockToken = generateMockToken();

function makeRequest(path, method, body) {
  return new Promise((resolve) => {
    const startTime = Date.now();
    const payloadData = body ? JSON.stringify(body) : null;

    const req = http.request(
      {
        hostname: HOST,
        port: PORT,
        path: path,
        method: method,
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${mockToken}`,
          ...(payloadData ? { 'Content-Length': Buffer.byteLength(payloadData) } : {}),
        },
      },
      (res) => {
        let responseData = '';
        res.on('data', (chunk) => {
          responseData += chunk;
        });
        res.on('end', () => {
          const latency = Date.now() - startTime;
          resolve({
            statusCode: res.statusCode,
            latency,
            success: res.statusCode >= 200 && res.statusCode < 300,
          });
        });
      }
    );

    req.on('error', (err) => {
      const latency = Date.now() - startTime;
      resolve({
        statusCode: 500,
        latency,
        success: false,
        error: err.message,
      });
    });

    if (payloadData) {
      req.write(payloadData);
    }
    req.end();
  });
}

async function runLoadTest() {
  console.log(`Starting Load Test: ${TOTAL_REQUESTS} requests, concurrency level: ${CONCURRENCY}...`);

  const results = [];
  const startTime = Date.now();

  const paths = [
    { path: '/v1/accounts/me', method: 'GET', body: null },
    { path: '/v1/topup/virtual-account', method: 'POST', body: { amount: 100000.0, bank_code: 'BCA' } },
    { path: '/v1/transactions', method: 'GET', body: null },
  ];

  for (let i = 0; i < TOTAL_REQUESTS; i += CONCURRENCY) {
    const batch = [];
    for (let j = 0; j < CONCURRENCY && i + j < TOTAL_REQUESTS; j++) {
      const reqSpec = paths[(i + j) % paths.length];
      batch.push(makeRequest(reqSpec.path, reqSpec.method, reqSpec.body));
    }
    const batchResults = await Promise.all(batch);
    results.push(...batchResults);
  }

  const totalTime = Date.now() - startTime;
  const latencies = results.map((r) => r.latency).sort((a, b) => a - b);
  const successCount = results.filter((r) => r.success).length;

  const p50 = latencies[Math.floor(latencies.length * 0.50)];
  const p90 = latencies[Math.floor(latencies.length * 0.90)];
  const p95 = latencies[Math.floor(latencies.length * 0.95)];
  const p99 = latencies[Math.floor(latencies.length * 0.99)];
  const rps = (results.length / (totalTime / 1000)).toFixed(2);

  const report = {
    total_requests: results.length,
    successful_requests: successCount,
    failed_requests: results.length - successCount,
    total_time_ms: totalTime,
    requests_per_second: rps,
    latencies: {
      min_ms: latencies[0],
      p50_ms: p50,
      p90_ms: p90,
      p95_ms: p95,
      p99_ms: p99,
      max_ms: latencies[latencies.length - 1],
    },
    target_met_p95_below_800ms: p95 < 800,
  };

  console.log('=== LOAD TEST SUMMARY ===');
  console.log(JSON.stringify(report, null, 2));
  return report;
}

if (require.main === module) {
  runLoadTest();
}

module.exports = { runLoadTest };
