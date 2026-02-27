const ts = () => new Date().toISOString();

function log(level, msg, meta = {}) {
  const line = JSON.stringify({ time: ts(), level, msg, ...meta });
  console.log(line);
}

export const logger = {
  info: (msg, meta) => log('INFO', msg, meta),
  warn: (msg, meta) => log('WARN', msg, meta),
  error: (msg, meta) => log('ERROR', msg, meta),
  req: (method, path, status, ms, userId) =>
    log('REQ', `${method} ${path}`, { status, ms: `${ms}ms`, userId: userId || '-' }),
};
