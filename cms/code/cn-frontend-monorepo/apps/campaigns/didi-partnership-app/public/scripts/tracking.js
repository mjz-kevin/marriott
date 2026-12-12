(function initTracking() {
  const appKey = window.TRACKING_APP_KEY;
  const trackDomain = window.TRACKING_TRACK_DOMAIN;
  if (!appKey || !trackDomain) {
    console.warn('[quick tracking] appKey or trackDomain is not set');
    return;
  }
  window.aplus_queue = window.aplus_queue || [];
  window.aplus_queue.push({
    action: 'aplus.setMetaInfo',
    arguments: ['appKey', appKey],
  });

  window.aplus_queue.push({
    action: 'aplus.setMetaInfo',
    arguments: ['trackDomain', trackDomain],
  });
})();
