document.addEventListener("DOMContentLoaded", function () {

    const dayButtons = document.querySelectorAll(".calendar-day-button");
    const sessionActivities = document.querySelectorAll(".calendar-session-activity");
    const recordActivities = document.querySelectorAll(".calendar-record-activity");

    const selectedDateText = document.getElementById("selectedCalendarDate");
    const emptyMessage = document.getElementById("calendarActivityEmpty");

    const modalElement = document.getElementById("calendarActivityModal");

    const activityModal = modalElement && typeof bootstrap !== "undefined" ? new bootstrap.Modal(modalElement) : null;

    // 기록 삭제 확인
    document.querySelectorAll(".calendar-record-delete-form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            const message = form.dataset.confirm;
            if (message && !confirm(message)) {
                event.preventDefault();
            }
        });
    });

    // 날짜 선택 및 활동 목록 갱신
    function selectCalendarDate(date, openModal) {
        const selectedDate = date;

        // 선택된 날짜 표시
        dayButtons.forEach(function (button) {
            button.classList.toggle("is-selected",button.dataset.date === selectedDate);
        });

        // 날짜 제목 변경
        if (selectedDateText) {
            selectedDateText.textContent = selectedDate.replaceAll("-", ".");
        }

        let visibleCount = 0;

        // 독서 기간 활동 표시
        sessionActivities.forEach(function (activity) {

            const startDate = activity.dataset.start;
            const endDate = activity.dataset.end;

            const isIncluded = selectedDate >= startDate && (endDate === "" || endDate === undefined || selectedDate <= endDate);

            activity.hidden = !isIncluded;

            if (isIncluded) {
                visibleCount++;
                // 기록 작성 링크에 선택한 날짜 전달
                const createLink = activity.querySelector(".calendar-record-create-link");

                if (createLink) {
                    const baseUrl = createLink.dataset.baseUrl;
                    createLink.href = baseUrl + "?recordDate=" + encodeURIComponent(selectedDate);
                }
            }
        });

        // 중간 독서 기록 표시
        recordActivities.forEach(function (activity) {

            const isIncluded = activity.dataset.date === selectedDate;

            activity.hidden = !isIncluded;

            if (isIncluded) {
                visibleCount++;
            }
        });

        // 활동이 없는 경우 안내 문구 표시
        if (emptyMessage) {
            emptyMessage.hidden = visibleCount > 0;
        }

        // 날짜를 직접 클릭한 경우 모달 열기
        if (openModal && activityModal) {
            activityModal.show();
        }
    }

    // 날짜 클릭 이벤트
    dayButtons.forEach(function (button) {
        button.addEventListener("click", function () {
            selectCalendarDate(button.dataset.date, true);
        });
    });

    // 오늘 날짜가 달력에 있으면 오늘 선택
    const todayButton = document.querySelector(".calendar-day-button.is-today");

    if (todayButton) {
        selectCalendarDate(todayButton.dataset.date, false);

    } else if (dayButtons.length > 0) {

        // 오늘이 표시된 달이 아니라면 해당 월의 1일 선택
        const firstCurrentMonthButton = Array.from(dayButtons).find(function (button) {
                return !button.closest(".calendar-day").classList.contains("other-month");
            }
        );

        if (firstCurrentMonthButton) {
            selectCalendarDate(firstCurrentMonthButton.dataset.date, false);
        }
    }

});
