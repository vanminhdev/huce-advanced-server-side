import http from 'k6/http';
import { check } from 'k6';
export const options = { insecureSkipTLSVerify: true, summaryTrendStats: ['med', 'p(95)', 'max'] };
export default function () {
  const tl = http.get(`${__ENV.DIA_CHI}/api/thong-tin`);
  check(tl, { 'mã 200': (r) => r.status === 200 });
}
