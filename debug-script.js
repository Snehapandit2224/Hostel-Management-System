// Paste this into Browser Console (F12) to see all network errors
console.log('=== HMS DEBUGGING SCRIPT ===');
console.log('Checking localStorage...');
console.log('Token:', localStorage.getItem('token') ? 'EXISTS (' + localStorage.getItem('token').length + ' chars)' : 'MISSING');
console.log('User:', localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')) : 'MISSING');

// Intercept all errors
window.addEventListener('error', (event) => {
  console.error('❌ ERROR EVENT:', event.message, event.filename, event.lineno);
});

// Intercept unhandled promise rejections
window.addEventListener('unhandledrejection', (event) => {
  console.error('❌ UNHANDLED PROMISE REJECTION:', event.reason);
});

// Log all fetch calls
const originalFetch = window.fetch;
window.fetch = function(...args) {
  const [url, options] = args;
  console.log(`[FETCH] ${options?.method || 'GET'} ${url}`);
  return originalFetch.apply(this, args)
    .then(response => {
      console.log(`[RESPONSE] ${response.status} ${url}`);
      return response;
    })
    .catch(error => {
      console.error(`❌ [FETCH ERROR] ${url}`, error.message);
      throw error;
    });
};

console.log('✓ Debugging script installed. Check console for all requests and errors.');
