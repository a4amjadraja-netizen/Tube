/* MyTube R9: keep YouTube's original player, controls and continuation handlers. */
(function () {
    'use strict';
    if (!(location.hostname === 'youtube.com' || location.hostname.endsWith('.youtube.com'))) return;
    if (window.__mytubeWatchR9) return;
    var wide = false, viewport = null, savedViewport = null, createdViewport = false;
    var style = document.createElement('style');
    style.id = 'mytube-desktop-r9';
    style.textContent = `
      ytd-rich-grid-media #video-title, ytd-video-renderer #video-title,
      ytd-compact-video-renderer #video-title, ytd-playlist-panel-video-renderer #video-title,
      .yt-lockup-metadata-view-model__title, .yt-lockup-metadata-view-model__title span {
        display:block !important; white-space:normal !important; -webkit-line-clamp:unset !important;
        max-height:none !important; overflow:visible !important; overflow-wrap:anywhere;
      }
      html[data-mytube-wide] ytd-watch-flexy:not([theater]):not([fullscreen]) #secondary-inner {
        max-height:calc(100vh - 80px); overflow-y:auto; overscroll-behavior-y:contain;
        scrollbar-width:thin;
      }
      html[data-mytube-wide] ytd-watch-flexy:not([theater]):not([fullscreen]) #secondary {
        position:sticky; top:64px; align-self:flex-start;
      }
      html[data-mytube-wide] ytd-playlist-panel-renderer #items { overscroll-behavior-y:contain; }
    `;
    (document.head || document.documentElement).appendChild(style);
    function configure(wantWide) {
        wide = !!wantWide;
        if (wide) {
            document.documentElement.setAttribute('data-mytube-wide','');
            if (!viewport || !viewport.isConnected) {
                viewport = document.querySelector('meta[name="viewport"]');
                createdViewport = !viewport;
                if (!viewport) {
                    viewport = document.createElement('meta'); viewport.name = 'viewport';
                    (document.head || document.documentElement).appendChild(viewport);
                }
                savedViewport = viewport.getAttribute('content');
            }
            // Wide desktop layout only on landscape/tablet; no forced width in portrait.
            var content = 'width=1280, user-scalable=yes';
            if (viewport.getAttribute('content') !== content) viewport.setAttribute('content',content);
        } else {
            document.documentElement.removeAttribute('data-mytube-wide');
            if (viewport && viewport.isConnected) {
                if (createdViewport) viewport.remove();
                else if (savedViewport === null) viewport.removeAttribute('content');
                else viewport.setAttribute('content',savedViewport);
            }
            viewport = null; savedViewport = null; createdViewport = false;
        }
    }
    function visible(el) { return !!(el && el.getClientRects().length && getComputedStyle(el).visibility !== 'hidden'); }
    function status() {
        var watch = document.querySelector('ytd-watch-flexy');
        var player = document.querySelector('#movie_player');
        var v = player && player.querySelector('video');
        var playlist = watch && watch.querySelector('ytd-playlist-panel-renderer');
        var secondary = watch && watch.querySelector('#secondary-inner');
        var count = playlist && visible(playlist) ? playlist.querySelectorAll('ytd-playlist-panel-video-renderer').length : 0;
        var related = secondary ? secondary.querySelectorAll('ytd-compact-video-renderer, yt-lockup-view-model, ytd-video-renderer').length : 0;
        var isWatch = location.pathname === '/watch';
        var mode = watch && watch.hasAttribute('theater') ? 'theater' : 'standard';
        var expectsPlaylist = /(?:^|[?&])list=[^&]+/.test(location.search || '');
        var side = !isWatch ? 'none' : count ? 'playlist' : expectsPlaylist ? 'waiting' : related ? 'related' : 'waiting';
        var sideCount = count || (expectsPlaylist ? 0 : related);
        // Player and sidebar readiness are independent of WebView page progress.
        var ready = !isWatch ? 'none' : v && v.readyState >= 2 ? 'ready' : 'waiting';
        var playing = v && !v.paused && !v.ended && v.readyState > 1 ? '1' : '0';
        return [playing, v ? Math.floor(Math.max(0,v.currentTime || 0)*1000) : 0, ready, side, sideCount, mode].join('|');
    }
    function toggleMode() {
        var b = document.querySelector('#movie_player .ytp-size-button');
        if (b && !b.disabled) { b.click(); return true; }
        return false;
    }
    // Let the site's own scroll and IntersectionObserver continuation logic run.
    // Retry never reloads the page, seeks the video, or starts another video.
    function retry() {
        configure(wide);
        var s = document.querySelector('ytd-watch-flexy #secondary-inner');
        if (s) s.dispatchEvent(new Event('scroll', {bubbles:true}));
        window.dispatchEvent(new Event('resize'));
        return status();
    }
    window.__mytubeWatchR9 = {configure:configure,status:status,toggleMode:toggleMode,retry:retry};
})();
