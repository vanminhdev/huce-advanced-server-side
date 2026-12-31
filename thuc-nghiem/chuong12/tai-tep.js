import http from 'k6/http';
import { check } from 'k6';
import crypto from 'k6/crypto';
const tep = crypto.randomBytes(Number(__ENV.MB || 20) * 1024 * 1024);
const dau = { headers: { 'Content-Type': 'application/octet-stream' }, timeout: '120s' };
export const options = { vus: Number(__ENV.VUS || 20), iterations: Number(__ENV.LAN || 100), summaryTrendStats: ['med', 'p(95)', 'max'] };
export default function () {
  if (__ENV.CACH === 'may-chu') {
    check(http.post(`${__ENV.DIA_CHI}/api/tep`, tep, dau), { 'tải được': (r) => r.status === 200 });
  } else {
    const url = http.post(`${__ENV.DIA_CHI}/api/tep/url`).json('url');
    check(http.put(url, tep, dau), { 'tải được': (r) => r.status === 200 });
  }
}
