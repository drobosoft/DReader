(function() {
    if (window.dreaderSelection && window.dreaderSelection.expandSelectionTo) { window.dreaderSelectionReady = Promise.resolve(true); return; }
    function log(message) { try { console.log('[DReaderSelection] ' + message); } catch (_) {} }
    log('selection.js script loaded');

    function getStride() {
        if (typeof window.dreaderStride === 'function') return window.dreaderStride();
        var docEl = document.documentElement;
        if (docEl) {
            var r = docEl.getBoundingClientRect();
            if (r && r.width > 0) return r.width;
        }
        return Math.max(1, window.innerWidth || 1);
    }

    function getExtraShift(paginator) {
        if (!paginator || !paginator.style || !paginator.style.transform) return 0;
        var m = paginator.style.transform.match(/translateX\((-?[\d.]+)px\)/);
        return m ? -parseFloat(m[1]) : 0;
    }

    function getScrollX(paginator) {
        return paginator ? (paginator.scrollLeft + getExtraShift(paginator)) : 0;
    }

    function visible(node) {
        var r = node.getBoundingClientRect();
        if (r.width <= 0 || r.height <= 0) return false;
        var vW = getStride();
        var vH = window.innerHeight || document.documentElement.clientHeight;
        var isWithinVertical = r.top < vH && r.bottom > 0;
        // Expand horizontal check to include current and next page (2 * viewport width)
        var isWithinHorizontal = r.left < (vW * 2) && r.right > 0;
        return isWithinVertical && isWithinHorizontal;
    }

    var paragraphIdSequence = 0;
    var pendingLayoutAnchor = null;
    var layoutRestoreScheduled = false;

    function captureLayoutAnchor() {
        var paginator = document.getElementById('dreader-paginator');
        var width = getStride();
        if (!paginator || width <= 0) return null;
        var paragraphIndex = readingAnchorOnCurrentPage();
        if (paragraphIndex === null) return null;
        var node = sourceBlocks()[paragraphIndex];
        if (!node) return null;
        var rect = node.getBoundingClientRect();
        var scrollX = getScrollX(paginator);
        var currentPage = Math.round(scrollX / width);
        var paragraphStartPage = Math.floor((rect.left + scrollX + 2) / width);
        return {
            paragraphIndex: paragraphIndex,
            pageOffset: Math.max(0, currentPage - paragraphStartPage),
            paragraphProgress: paragraphProgressOnPage(node, paginator, width),
            scrollX: scrollX
        };
    }

    function restoreLayoutAnchor(anchor) {
        if (!anchor) return;
        if (pendingLayoutAnchor === null) pendingLayoutAnchor = anchor;
        if (layoutRestoreScheduled) return;
        layoutRestoreScheduled = true;
        requestAnimationFrame(function() {
            layoutRestoreScheduled = false;
            var saved = pendingLayoutAnchor;
            pendingLayoutAnchor = null;
            var paginator = document.getElementById('dreader-paginator');
            var width = getStride();
            if (!paginator || width <= 0 || !saved) return;
            var currentX = getScrollX(paginator);
            var maxScrollLeft = Math.max(0, paginator.scrollWidth - paginator.clientWidth);
            var wasClampedByShorterLayout = saved.scrollX > maxScrollLeft &&
                Math.abs(paginator.scrollLeft - maxScrollLeft) <= 2;
            if (Math.abs(currentX - saved.scrollX) > 2 && !wasClampedByShorterLayout) {
                if (window.AndroidBridge && typeof window.AndroidBridge.onPaginationUpdated === 'function') {
                    window.AndroidBridge.onPaginationUpdated();
                }
                return;
            }
            var node = sourceBlocks()[saved.paragraphIndex];
            if (!node) return;
            var targetPage = pageForParagraphProgress(node, saved.paragraphProgress, width, paginator);
            if (targetPage === null) {
                var rect = node.getBoundingClientRect();
                var paragraphStartPage = Math.floor((rect.left + getScrollX(paginator) + 2) / width);
                targetPage = paragraphStartPage + saved.pageOffset;
            }
            var totalPages = Math.max(1, Math.ceil((paginator.scrollWidth - 2) / width));
            targetPage = Math.max(0, Math.min(totalPages - 1, targetPage));
            if (typeof dreaderGoToPage === 'function') {
                dreaderGoToPage(targetPage + 1);
            } else {
                paginator.scrollLeft = Math.max(0, targetPage * width);
            }
            if (window.AndroidBridge && typeof window.AndroidBridge.onPaginationUpdated === 'function') {
                window.AndroidBridge.onPaginationUpdated();
            }
        });
    }

    function paragraphFragments(node) {
        return Array.from(node.getClientRects()).filter(function(rect) {
            return rect.width > 0 && rect.height > 0;
        });
    }

    function paragraphProgressOnPage(node, paginator, width) {
        var fragments = paragraphFragments(node);
        if (fragments.length <= 1) return null;
        var scrollX = getScrollX(paginator);
        var pageLeft = Math.round(scrollX / width) * width;
        var pageRight = pageLeft + width;
        var pageIndex = fragments.findIndex(function(rect) {
            var left = rect.left + scrollX;
            return left < pageRight && left + rect.width > pageLeft;
        });
        if (pageIndex < 0) return null;
        return pageIndex / (fragments.length - 1);
    }

    function pageForParagraphProgress(node, progress, width, paginator) {
        if (typeof progress !== 'number' || !isFinite(progress)) return null;
        var fragments = paragraphFragments(node);
        if (fragments.length === 0) return null;
        var scrollX = getScrollX(paginator);
        var fragmentIndex = Math.round(Math.max(0, Math.min(1, progress)) * (fragments.length - 1));
        var absoluteLeft = fragments[fragmentIndex].left + scrollX;
        return Math.max(0, Math.floor((absoluteLeft + 2) / width));
    }

    function paragraphId(node) {
        if (!node.dataset.dreaderParagraphId) {
            node.dataset.dreaderParagraphId = 'dreader-p-' + (++paragraphIdSequence);
        }
        return node.dataset.dreaderParagraphId;
    }

    function pageIdentity() {
        return (document.documentElement.getAttribute('data-chapter-id') || location.href || 'active-page').split('#')[0];
    }

    function paragraphFor(domId) {
        return document.querySelector('[data-dreader-paragraph-id="' + domId + '"]');
    }

    function escapeHtml(str) {
        return (str || '').replace(/[&<>"']/g, function(c) {
            return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
        });
    }

    function getParagraphIndent(node) {
        if (!node) return '1.5em';
        try {
            var indent = window.getComputedStyle(node).textIndent;
            if (indent && indent !== '0px' && indent !== '0') {
                return indent;
            }
        } catch (_) {}
        return '1.5em';
    }

    function ensureTranslationPair(node) {
        var parent = node.parentElement;
        if (parent && parent.classList.contains('dreader-translation-pair')) return parent;

        var wrapper = document.createElement('div');
        wrapper.className = 'dreader-translation-pair';
        node.parentNode.insertBefore(wrapper, node);
        wrapper.appendChild(node);
        return wrapper;
    }

    function unwrapTranslationPair(node) {
        var wrapper = node.parentElement;
        if (!wrapper || !wrapper.classList.contains('dreader-translation-pair')) return;
        while (wrapper.firstChild) {
            wrapper.parentNode.insertBefore(wrapper.firstChild, wrapper);
        }
        wrapper.remove();
    }

    function inject(domId, html, isPending) {
        var node = paragraphFor(domId);
        if (!node) return false;
        var readingAnchor = captureLayoutAnchor();

        var pair = ensureTranslationPair(node);
        pair.classList.remove('dreader-translation-pair-chunked');
        var old = pair.querySelector(':scope > [data-dreader-for="' + domId + '"]');
        if (old && old.getAttribute('data-dreader-for') === domId) {
            old.remove();
        }

        var indent = getParagraphIndent(node);
        var block = document.createElement('div');
        block.className = 'dreader-translation' + (isPending ? ' dreader-pending' : '');
        block.setAttribute('data-dreader-for', domId);
        block.style.cssText = 'text-indent: ' + indent + ' !important;';
        block.innerHTML = html;

        pair.appendChild(block);
        if (!isPending) node.dataset.dreaderStatus = 'translated';
        restoreLayoutAnchor(readingAnchor);
        return true;
    }

    function injectChunks(domId, chunks) {
        var node = paragraphFor(domId);
        if (!node) return false;
        var readingAnchor = captureLayoutAnchor();
        var pair = ensureTranslationPair(node);
        pair.classList.add('dreader-translation-pair-chunked');

        if (!node.dataset.dreaderOriginalHtml) {
            node.dataset.dreaderOriginalHtml = node.innerHTML;
        }

        var old = pair.querySelector(':scope > [data-dreader-for="' + domId + '"]');
        if (old && old.getAttribute('data-dreader-for') === domId) {
            old.remove();
        }

        var indent = getParagraphIndent(node);
        var html = '';
        var lastIdx = chunks.length - 1;

        chunks.forEach(function(c, i) {
            var isFirst = (i === 0);
            var isLast = (i === lastIdx);
            var chunkClass = 'dreader-chunk' + (isFirst ? ' first' : '');
            var origStyle = isFirst ? ' style="text-indent: ' + indent + ' !important;"' : ' style="text-indent: 0 !important; margin-top: 0.6em !important;"';
            var transStyle = isFirst ? ' style="text-indent: ' + indent + ' !important;"' : ' style="text-indent: 0 !important;"';

            var marker = isLast ? '' : ' <span class="dreader-chunk-marker">↪</span>';

            var origText = escapeHtml(c.original) + marker;
            var transText = escapeHtml(c.translation).replace(/\n/g, '<br>') + marker;

            html += '<div class="' + chunkClass + '">';
            html += '<p class="dreader-chunk-orig"' + origStyle + '>' + origText + '</p>';
            html += '<div class="dreader-translation"' + transStyle + '>' + transText + '</div>';
            html += '</div>';
        });

        node.innerHTML = html;
        node.dataset.dreaderStatus = 'translated';
        restoreLayoutAnchor(readingAnchor);
        return true;
    }

    function isInsideDReaderElement(node) {
        var cur = node;
        while (cur && cur !== document.body) {
            if (cur.classList && (
                cur.classList.contains('dreader-translation') ||
                cur.classList.contains('dreader-chunk') ||
                cur.classList.contains('dreader-chunk-wrapper') ||
                cur.classList.contains('dreader-chunk-orig') ||
                cur.classList.contains('dreader-pending') ||
                cur.classList.contains('dreader-error')
            )) {
                return true;
            }
            cur = cur.parentElement;
        }
        return false;
    }

    var sourceBlocksCache = null;
    var sourceBlocksCacheable = typeof MutationObserver !== 'undefined' && !!document.documentElement;
    if (sourceBlocksCacheable) {
        var sourceBlocksObserver = new MutationObserver(function(mutations) {
            for (var i = 0; i < mutations.length; i++) {
                if (mutations[i].type === 'childList' || mutations[i].type === 'characterData' ||
                    mutations[i].attributeName === 'class') {
                    sourceBlocksCache = null;
                    return;
                }
            }
        });
        sourceBlocksObserver.observe(document.documentElement, {
            childList: true,
            subtree: true,
            characterData: true,
            attributes: true,
            attributeFilter: ['class']
        });
    }

    function sourceBlocks() {
        if (sourceBlocksCacheable && sourceBlocksCache) return sourceBlocksCache;
        var nodes = Array.from(document.querySelectorAll('p, li, blockquote, h1, h2, h3, h4, h5, h6'))
            .filter(function(node) {
                if (isInsideDReaderElement(node)) return false;
                if ((node.textContent || '').trim().length === 0) return false;
                return node.offsetParent !== null || node.getClientRects().length > 0;
            });
        if (sourceBlocksCacheable) sourceBlocksCache = nodes;
        return nodes;
    }

    function readingAnchorOnCurrentPage() {
        var paginator = document.getElementById('dreader-paginator');
        var width = getStride();
        if (!paginator || width <= 0) return null;
        var scrollX = getScrollX(paginator);
        var pageLeft = Math.round(scrollX / width) * width;
        var pageRight = pageLeft + width;
        var nodes = sourceBlocks();
        if (nodes.length === 0) return null;

        var lo = 0, hi = nodes.length - 1, firstCandidate = 0;
        while (lo <= hi) {
            var mid = (lo + hi) >> 1;
            var candidateRect = nodes[mid].getBoundingClientRect();
            var candidateRight = candidateRect.right + scrollX;
            if (candidateRight <= pageLeft + 2) {
                lo = mid + 1;
            } else {
                firstCandidate = mid;
                hi = mid - 1;
            }
        }

        var start = Math.max(0, firstCandidate - 3);
        var vH = window.innerHeight || document.documentElement.clientHeight;
        for (var i = start; i < nodes.length; i++) {
            var rect = nodes[i].getBoundingClientRect();
            var left = rect.left + scrollX;
            var right = rect.right + scrollX;
            if (left >= pageRight - 2 && i > firstCandidate + 8) break;
            if (right > pageLeft + 2 && left < pageRight - 2 && rect.bottom > 0 && rect.top < vH) return i;
        }
        return null;
    }

    function restoreReadingAnchor(paragraphIndex, pageOffset, paragraphProgress) {
        var paginator = document.getElementById('dreader-paginator');
        var width = getStride();
        var node = sourceBlocks()[paragraphIndex];
        if (!paginator || !node || width <= 0) return false;
        var page = pageForParagraphProgress(node, paragraphProgress, width, paginator);
        if (page === null) {
            var rect = node.getBoundingClientRect();
            var absoluteLeft = rect.left + getScrollX(paginator);
            page = Math.max(0, Math.floor((absoluteLeft + 2) / width)) + Math.max(0, pageOffset || 0);
        }
        if (typeof dreaderGoToPage === 'function') dreaderGoToPage(page + 1);
        return true;
    }

    function getReadingAnchor() {
        var paginator = document.getElementById('dreader-paginator');
        var width = getStride();
        if (!paginator || width <= 0) return null;
        var paragraphIndex = readingAnchorOnCurrentPage();
        if (paragraphIndex === null) return null;
        var node = sourceBlocks()[paragraphIndex];
        if (!node) return null;
        var rect = node.getBoundingClientRect();
        var scrollX = getScrollX(paginator);
        var currentPage = Math.round(scrollX / width);
        var paragraphStartPage = Math.floor((rect.left + scrollX + 2) / width);
        return JSON.stringify({
            paragraphIndex: paragraphIndex,
            pageOffset: Math.max(0, currentPage - paragraphStartPage),
            paragraphProgress: paragraphProgressOnPage(node, paginator, width)
        });
    }

    var reWord = /[\w\u00C0-\u017F\u0400-\u04FF\u0370-\u03FF]/;

    window.dreaderSelection = {
        getVisibleParagraphs: function() {
            var page = pageIdentity();
            var nodes = sourceBlocks().filter(visible);
            var out = [];
            var seen = {};

            nodes.forEach(function(n, i) {
                var domId = paragraphId(n);
                var stableId = page + '::' + domId;
                var text = (n.innerText || '').trim();
                if (!seen[stableId]) {
                    seen[stableId] = true;
                    var prev = nodes[i - 1];
                    var next = nodes[i + 1];
                    out.push({
                        stableId: stableId,
                        domId: domId,
                        text: text,
                        status: n.dataset.dreaderStatus || '',
                        prevText: prev ? (prev.innerText || '').trim() : '',
                        nextText: next ? (next.innerText || '').trim() : ''
                    });
                }
            });
            return JSON.stringify({ page: page, paragraphs: out });
        },

        getReadingAnchor: getReadingAnchor,
        restoreReadingAnchor: restoreReadingAnchor,

        getParagraphAtPoint: function(x, y) {
            var el = document.elementFromPoint(x, y);
            if (!el || isInsideDReaderElement(el)) return null;
            var cur = el;
            while (cur && cur !== document.body) {
                var tag = cur.tagName ? cur.tagName.toLowerCase() : '';
                if (['p', 'li', 'blockquote', 'h1', 'h2', 'h3', 'h4', 'h5', 'h6'].indexOf(tag) !== -1 && !isInsideDReaderElement(cur)) {
                    if (cur.dataset.dreaderStatus) return null;
                    var domId = paragraphId(cur);
                    var text = (cur.innerText || '').trim();
                    return JSON.stringify({ domId: domId, text: text });
                }
                cur = cur.parentElement;
            }
            return null;
        },

        getImageAtPoint: function(x, y) {
            var el = document.elementFromPoint(x, y);
            if (!el) return null;
            var image = el.closest ? el.closest('img') : null;
            if (!image) {
                var link = el.closest ? el.closest('a') : null;
                image = link ? link.querySelector('img') : null;
            }
            var url = image && (image.currentSrc || image.src || image.getAttribute('src'));
            return url ? JSON.stringify({ url: url }) : null;
        },

        setPending: function(domId) {
            var node = paragraphFor(domId);
            if (node) node.dataset.dreaderStatus = 'pending';
            return inject(domId, 'Translating...', true);
        },

        injectTranslation: function(domId, text, chunksJson) {
            var chunks = null;
            if (chunksJson) {
                try {
                    chunks = typeof chunksJson === 'string' ? JSON.parse(chunksJson) : chunksJson;
                } catch (_) {}
            }

            if (chunks && Array.isArray(chunks) && chunks.length > 1) {
                return injectChunks(domId, chunks);
            }

            var escaped = escapeHtml(text);
            return inject(domId, escaped.replace(/\n/g, '<br>'), false);
        },

        injectTranslationError: function(domId, message, retryInSeconds) {
            var escaped = escapeHtml(message);
            var msgHtml = (escaped.indexOf('Error') === 0 || escaped.indexOf('API Error') === 0 || escaped.indexOf('Config') === 0 || escaped.indexOf('HTTP') === 0) ? escaped : 'Error: ' + escaped;
            if (retryInSeconds > 0) {
                msgHtml = 'Rate limited. Retry in ' + retryInSeconds + 's...';
            }
            var html = '<span style="font-size:0.8em;opacity:0.9;font-weight:bold">' + msgHtml + '</span> <button class="dreader-retry-btn" onclick="AndroidBridge.retryTranslation(\'' + domId + '\')">↻</button>';
            var result = inject(domId, html, false);
            if (result) {
                var node = paragraphFor(domId);
                if (node) node.dataset.dreaderStatus = 'error';
            }
            return result;
        },

        resetStatus: function(domId) {
            var node = paragraphFor(domId);
            if (node) {
                var readingAnchor = captureLayoutAnchor();
                if (node.dataset.dreaderOriginalHtml) {
                    node.innerHTML = node.dataset.dreaderOriginalHtml;
                    delete node.dataset.dreaderOriginalHtml;
                }
                node.removeAttribute('data-dreader-status');
                var pair = node.parentElement;
                var old = pair && pair.classList.contains('dreader-translation-pair')
                    ? pair.querySelector(':scope > [data-dreader-for="' + domId + '"]')
                    : node.nextElementSibling;
                if (old && old.getAttribute('data-dreader-for') === domId) {
                    old.remove();
                }
                unwrapTranslationPair(node);
                restoreLayoutAnchor(readingAnchor);
                return true;
            }
            return false;
        },

        setTranslationVisibility: function(visible) {
            var style = document.getElementById('dreader-translation-visibility');
            if (!style) {
                style = document.createElement('style');
                style.id = 'dreader-translation-visibility';
                document.head.appendChild(style);
            }
            style.innerHTML = visible ? '' : '.dreader-translation, .dreader-chunk-wrapper { display: none !important; }';
        },

        clearTranslations: function() {
            var readingAnchor = captureLayoutAnchor();
            var translations = document.querySelectorAll('.dreader-translation, .dreader-chunk-wrapper');
            translations.forEach(function(el) { el.remove(); });
            var paragraphs = document.querySelectorAll('[data-dreader-status], [data-dreader-original-html]');
            paragraphs.forEach(function(el) {
                if (el.dataset.dreaderOriginalHtml) {
                    el.innerHTML = el.dataset.dreaderOriginalHtml;
                    delete el.dataset.dreaderOriginalHtml;
                }
                el.removeAttribute('data-dreader-status');
                el.removeAttribute('data-dreader-paragraph-id');
            });
            document.querySelectorAll('.dreader-translation-pair').forEach(function(pair) {
                while (pair.firstChild) {
                    pair.parentNode.insertBefore(pair.firstChild, pair);
                }
                pair.remove();
            });
            restoreLayoutAnchor(readingAnchor);
            return true;
        },

        setKeepTranslationTogether: function(enabled, preserveAnchor) {
            var paginator = document.getElementById('dreader-paginator');
            if (!paginator) return false;
            var shouldKeepTogether = !!enabled;
            var isKeepingTogether = paginator.classList.contains('dreader-keep-translation-together');
            if (isKeepingTogether === shouldKeepTogether) return true;

            var readingAnchor = preserveAnchor === false ? null : captureLayoutAnchor();
            paginator.classList.toggle('dreader-keep-translation-together', shouldKeepTogether);
            restoreLayoutAnchor(readingAnchor);
            return true;
        },

        initReaderStyles: function() {
            if (!document.getElementById('dreader-internal-styles')) {
                var s = document.createElement('style');
                s.id = 'dreader-internal-styles';
                s.innerHTML = `
                    #dreader-paginator.dreader-keep-translation-together .dreader-translation-pair {
                        display: block !important;
                        break-inside: avoid !important;
                        -webkit-column-break-inside: avoid !important;
                        page-break-inside: avoid !important;
                    }
                    #dreader-paginator.dreader-keep-translation-together .dreader-translation-pair.dreader-translation-pair-chunked {
                        break-inside: auto !important;
                        -webkit-column-break-inside: auto !important;
                        page-break-inside: auto !important;
                    }
                    #dreader-paginator.dreader-keep-translation-together .dreader-translation-pair-chunked .dreader-chunk {
                        display: block !important;
                        break-inside: avoid !important;
                        -webkit-column-break-inside: avoid !important;
                        page-break-inside: avoid !important;
                    }
                    .dreader-translation {
                        color: #000 !important;
                        font-style: normal !important;
                        font-family: var(--dreader-translation-font-family, inherit) !important;
                        font-size: var(--dreader-translation-font-size) !important;
                        margin-top: 2px !important;
                        margin-bottom: 8px !important;
                        display: block !important;
                        border-left: 2px solid #000 !important;
                        padding-left: 10px !important;
                        break-inside: avoid !important;
                        -webkit-column-break-inside: avoid !important;
                        text-indent: inherit;
                    }
                    .dreader-chunk-orig {
                        color: #000 !important;
                        font-family: inherit;
                        font-size: inherit;
                        font-style: inherit;
                        font-weight: inherit;
                    }
                    .dreader-chunk.first .dreader-translation,
                    .dreader-chunk.first p.dreader-chunk-orig {
                        text-indent: inherit;
                    }
                    .dreader-chunk:not(.first) .dreader-translation,
                    .dreader-chunk:not(.first) p.dreader-chunk-orig {
                        text-indent: 0 !important;
                    }
                    .dreader-chunk-marker {
                        display: inline-block !important;
                        font-size: 0.85em !important;
                        opacity: 0.55 !important;
                        margin-left: 4px !important;
                        font-style: normal !important;
                        font-weight: bold !important;
                        user-select: none !important;
                        -webkit-user-select: none !important;
                    }
                    .dreader-pending { color: #666 !important; }
                    .dreader-error {
                        color: #000 !important;
                        background: #fff !important;
                        padding: 4px 10px !important;
                        border: 2px solid #000 !important;
                        font-size: var(--dreader-translation-font-size) !important;
                        font-style: normal !important;
                        margin-top: 2px !important;
                        margin-bottom: 8px !important;
                    }
                    .dreader-retry-btn {
                        background: #000 !important;
                        border: 1px solid #000 !important;
                        border-radius: 4px !important;
                        color: #fff !important;
                        cursor: pointer !important;
                        font-size: 16px !important;
                        padding: 2px 8px !important;
                        margin-left: 12px !important;
                        display: inline-block !important;
                        line-height: 1.2 !important;
                        font-weight: bold !important;
                    }
                    .dreader-retry-btn:active { background: #ddd !important; }
                    ::selection {
                        background: #cccccc !important;
                        color: #000000 !important;
                    }
                    * {
                        -webkit-tap-highlight-color: transparent !important;
                    }
                `;
                document.head.appendChild(s);
            }
        },

        getSelectedText: function() {
            return window.getSelection().toString().trim();
        },

        clearSelection: function() {
            window.getSelection().removeAllRanges();
        },

        getWordRangeAt: function(x, y) {
            var range, targetNode, offset;
            if (document.caretRangeFromPoint) {
                range = document.caretRangeFromPoint(x, y);
                if (range) {
                    targetNode = range.startContainer;
                    offset = range.startOffset;
                }
            } else if (document.caretPositionFromPoint) {
                var pos = document.caretPositionFromPoint(x, y);
                if (pos) {
                    targetNode = pos.offsetNode;
                    offset = pos.offset;
                }
            }

            if (targetNode && targetNode.nodeType === Node.TEXT_NODE) {
                var text = targetNode.textContent;
                var start = offset;
                var end = offset;
                while (start > 0 && reWord.test(text[start - 1])) start--;
                while (end < text.length && reWord.test(text[end])) end++;
                var wordRange = document.createRange();
                wordRange.setStart(targetNode, start);
                wordRange.setEnd(targetNode, end);
                return wordRange;
            }
            return null;
        },

        packageSelection: function(sel) {
            var text = sel.toString().trim();
            if (!text) return null;
            var range = sel.getRangeAt(0);
            var container = range.commonAncestorContainer;
            if (container.nodeType !== Node.ELEMENT_NODE) container = container.parentElement;
            var context = (container.innerText || container.textContent || "").trim();
            if (context.length > 500) {
                var start = Math.max(0, context.indexOf(text) - 200);
                context = context.substring(start, start + 450);
            }
            return JSON.stringify({ term: text, context: context });
        },

        selectWordAt: function(x, y) {
            var wordRange = this.getWordRangeAt(x, y);
            if (wordRange) {
                var sel = window.getSelection();
                sel.removeAllRanges();
                sel.addRange(wordRange);
                this.initialRange = wordRange.cloneRange();
                return this.packageSelection(sel);
            }
            return null;
        },

        expandSelectionTo: function(x, y) {
            var sel = window.getSelection();
            if (!this.initialRange) return this.selectWordAt(x, y);

            var currentWordRange = this.getWordRangeAt(x, y);
            if (!currentWordRange) return this.packageSelection(sel);

            var startNode = this.initialRange.startContainer;
            var startOffset = this.initialRange.startOffset;
            var endNode = currentWordRange.endContainer;
            var endOffset = currentWordRange.endOffset;

            if (startNode.compareDocumentPosition(currentWordRange.startContainer) & Node.DOCUMENT_POSITION_PRECEDING ||
                (startNode === currentWordRange.startContainer && startOffset > currentWordRange.startOffset)) {
                startNode = currentWordRange.startContainer;
                startOffset = currentWordRange.startOffset;
                endNode = this.initialRange.endContainer;
                endOffset = this.initialRange.endOffset;
            }

            var newRange = document.createRange();
            newRange.setStart(startNode, startOffset);
            newRange.setEnd(endNode, endOffset);

            sel.removeAllRanges();
            sel.addRange(newRange);
            return this.packageSelection(sel);
        }
    };

    window.dreaderSelectionReady = Promise.resolve(true);
    window.dreaderSelection.initReaderStyles();

    document.addEventListener('contextmenu', function(e) {
        var target = e.target;
        if (target && (target.tagName === 'IMG' || target.tagName === 'IMAGE' || target.tagName === 'svg')) {
            var src = target.currentSrc || target.src || target.getAttribute('xlink:href') || target.getAttribute('href');
            if (src && window.AndroidBridge && typeof window.AndroidBridge.openImageViewer === 'function') {
                e.preventDefault();
                window.AndroidBridge.openImageViewer(src);
            }
        }
    }, true);

    var imgTouchTimer = null;
    document.addEventListener('touchstart', function(e) {
        var target = e.target;
        if (target && (target.tagName === 'IMG' || target.tagName === 'IMAGE')) {
            var src = target.currentSrc || target.src || target.getAttribute('xlink:href') || target.getAttribute('href');
            if (src) {
                imgTouchTimer = setTimeout(function() {
                    if (window.AndroidBridge && typeof window.AndroidBridge.openImageViewer === 'function') {
                        window.AndroidBridge.openImageViewer(src);
                    }
                }, 600);
            }
        }
    }, {passive: true});

    document.addEventListener('touchend', function() {
        if (imgTouchTimer) { clearTimeout(imgTouchTimer); imgTouchTimer = null; }
    }, {passive: true});

    document.addEventListener('touchmove', function() {
        if (imgTouchTimer) { clearTimeout(imgTouchTimer); imgTouchTimer = null; }
    }, {passive: true});
})();
