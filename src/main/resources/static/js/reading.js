// 독서 기록 접기/펼치기
function toggleReadingSessions(button) {
    // 현재 도서 카드의 독서 기록 목록
    const readingInfo = button.closest('.reading-info');
    const sessions = readingInfo.querySelectorAll('.reading-session-row');

    // 현재 펼쳐진 상태인지 확인
    const isExpanded = button.classList.contains('expanded');

    // 4번째 기록부터 표시/숨김
    sessions.forEach((session, index) => {
        if (index >= 3) {
            session.classList.toggle('reading-session-hidden', isExpanded);
        }
    });

    // 버튼 상태 변경
    button.classList.toggle('expanded');
    button.setAttribute('aria-expanded', !isExpanded);
    // 버튼 글자 변경
    button.textContent = isExpanded ? '더보기' : '접기 ↑';
}