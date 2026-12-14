// 독서 목표 저장
const goalForm = document.getElementById('goalForm');

if (goalForm) {
    goalForm.addEventListener('submit', async function(event) {
        // 기본 form 제출 동작 방지
        event.preventDefault();
        // 이전 메시지 숨기기
        document.getElementById('goalSuccess').hidden = true;
        document.getElementById('goalModalError').hidden = true;
        // 입력한 목표 값 가져오기
        const formData = new FormData(goalForm);
        // 입력값 확인
        const yearlyTarget = Number(formData.get('yearlyTarget'));
        const monthlyTarget = Number(formData.get('monthlyTarget'));
        // 목표 권수 유효성 검사
        if (
            !Number.isInteger(yearlyTarget) ||
            yearlyTarget < 1 || yearlyTarget > 1000 ||
            !Number.isInteger(monthlyTarget) ||
            monthlyTarget < 1 || monthlyTarget > 100
        ) {
            const goalError = document.getElementById('goalModalError');
            goalError.textContent = document.getElementById('goalMessageArea').dataset.errorMessage;
            goalError.hidden = false;

            return;
        }
        // 서버에 목표 저장 요청
        const response = await fetch(goalForm.action, {
            method: 'POST', body: new URLSearchParams(formData)
        });
        // 서버 응답을 JSON으로 변환
        const result = await response.json();
        console.log(result);

        // 저장 성공 시 화면 업데이트
        if(result.success) {
            const yearlyRate = Math.round(result.yearlyCompletedCount / result.yearlyTarget * 100);

            document.getElementById('yearlyCurrent').textContent = result.yearlyCompletedCount;
            document.getElementById('yearlyTotal').textContent = result.yearlyTarget;
            document.getElementById('yearlyProgress').style.width = Math.min(yearlyRate, 100) + '%';
            document.getElementById('yearlyPercentage').textContent = yearlyRate + '%';

            const monthlyRate = Math.round(result.monthlyCompletedCount / result.monthlyTarget * 100);

            document.getElementById('monthlyCurrent').textContent = result.monthlyCompletedCount;
            document.getElementById('monthlyTotal').textContent = result.monthlyTarget;
            document.getElementById('monthlyProgress').style.width = Math.min(monthlyRate, 100) + '%';
            document.getElementById('monthlyPercentage').textContent = monthlyRate + '%';

            // 목표 설정 모달 닫기
            const goalModal = document.getElementById('goalModal');
            bootstrap.Modal.getOrCreateInstance(goalModal).hide();
            // 성공 메시지 표시
            const goalSuccess = document.getElementById('goalSuccess');
            goalSuccess.hidden = false;
        } else {
            // 오류 메시지 표시
            const goalError = document.getElementById('goalModalError');
            goalError.textContent = document.getElementById('goalMessageArea').dataset.errorMessage;
            goalError.hidden = false;
        }
    });
}

// 현재 비밀번호 확인
const passwordCheckForm = document.getElementById('passwordCheckForm');

if (passwordCheckForm) {
    passwordCheckForm.addEventListener('submit', async function(event) {
        event.preventDefault();

        const currentPassword = document.getElementById('currentPassword');
        const message = document.getElementById('passwordCheckMessage');
        // 이전 메시지 초기화
        message.hidden = true;
        message.className = 'password-check-message';
        // 비밀번호 입력 여부 확인
        if (currentPassword.value.trim() === '') {
            message.textContent = message.dataset.emptyMessage;
            message.classList.add('error');
            message.hidden = false;
            return;
        }
        try {
            // CSRF 토큰 가져오기
            const csrfToken = document.querySelector('meta[name="_csrf"]').content;
            const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

            // 서버에 비밀번호 확인 요청
            const response = await fetch('/members/mypage/check-password', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded', [csrfHeader]: csrfToken},
                body: new URLSearchParams({currentPassword: currentPassword.value})
            });
            const result = await response.json();

            // 비밀번호 일치 여부 확인
            if (response.ok && result.success) {
                // 비밀번호 확인 모달 닫기
                const passwordModalElement = document.getElementById('passwordCheckModal');
                const passwordModal = bootstrap.Modal.getInstance(passwordModalElement);
                // 기존 모달이 완전히 닫힌 후 프로필 수정 모달 열시
                passwordModalElement.addEventListener('hidden.bs.modal', function () {
                    const profileModal = new bootstrap.Modal(document.getElementById('profileEditModal'));
                    profileModal.show();
                }, { once: true });
                passwordModal.hide();
                return;
            } else {
                message.textContent = message.dataset.errorMessage;
                message.classList.add('error');
            }
            message.hidden = false;
        }catch (error) {
            message.textContent = message.dataset.serverErrorMessage;
            message.classList.add('error');
            message.hidden = false;

            console.error(error);
        }
    });
}

//비밀번호 확인 모달 닫힐 때 초기화
const passwordCheckModalElement = document.getElementById('passwordCheckModal');
if (passwordCheckModalElement) {
    passwordCheckModalElement.addEventListener('hidden.bs.modal', function () {
        // 비밀번호 입력값 초기화
        document.getElementById('currentPassword').value = '';
        // 확인 메시지 초기화
        const message = document.getElementById('passwordCheckMessage');
        message.textContent = '';
        message.hidden = true;
        message.className = 'password-check-message';
    });
}

// 프로필 이미지 선택 모달 열기
const editProfileSelectBtn = document.getElementById('editProfileSelectBtn');

if (editProfileSelectBtn) {
    editProfileSelectBtn.addEventListener('click', function () {
        const editProfileModal = new bootstrap.Modal(document.getElementById('editProfileModal'));
        editProfileModal.show();
    });
}

// 프로필 이미지 선택 완료
const editProfileSelectConfirmBtn = document.getElementById('editProfileSelectConfirmBtn');

if (editProfileSelectConfirmBtn) {
    editProfileSelectConfirmBtn.addEventListener('click', function () {
        const selectedImage = document.querySelector('input[name="editProfileOption"]:checked');
        if (!selectedImage) {
            return;
        }
        // 선택한 이미지 파일명 저장
        document.getElementById('editProfileImage').value = selectedImage.value;
        // 프로필 이미지 미리보기 변경
        document.getElementById('editProfilePreview').src = '/images/profiles/' + selectedImage.value;
        // 이미지 선택 모달 닫기
        const editProfileModal = bootstrap.Modal.getInstance(document.getElementById('editProfileModal'));
        editProfileModal.hide();
    });
}

// 프로필 수정 - 새 비밀번호 확인
const newPassword = document.getElementById('newPassword');
const passwordConfirm = document.getElementById('passwordConfirm');
const passwordChangeMessage = document.getElementById('passwordChangeMessage');

if (newPassword && passwordConfirm && passwordChangeMessage) {
    function  checkPasswordMatch() {
        //이전 메시지 초기화
        passwordChangeMessage.hidden = true;
        passwordChangeMessage.textContent = '';
        passwordChangeMessage.className = 'profile-edit-message';
        // 두 입력란이 모두 비어 있으면 변경하지 않는 상태
        if (newPassword.value === '' && passwordConfirm.value === '') {
            return true;
        }
        // 한쪽만 입력한 경우
        if (newPassword.value === '' || passwordConfirm.value === '') {
            passwordChangeMessage.textContent = passwordChangeMessage.dataset.emptyMessage;
            passwordChangeMessage.classList.add('error');
            passwordChangeMessage.hidden = false;
            return false;
        }
        // 비밀번호 일치 여부 확인
        if (newPassword.value !== passwordConfirm.value) {
            passwordChangeMessage.textContent = passwordChangeMessage.dataset.errorMessage;
            passwordChangeMessage.classList.add('error');
            passwordChangeMessage.hidden = false;
            return false;
        }
        // 비밀번호가 일치하는 경우
        passwordChangeMessage.textContent = passwordChangeMessage.dataset.successMessage;
        passwordChangeMessage.classList.add('success');
        passwordChangeMessage.hidden = false;

        return true;
    }
    newPassword.addEventListener('input', checkPasswordMatch);
    passwordConfirm.addEventListener('input', checkPasswordMatch);
}

// 프로필 수정
const profileEditForm = document.getElementById('profileEditForm');

if (profileEditForm) {
    const editNickname = document.getElementById('editNickname');
    const editEmail = document.getElementById('editEmail');
    const nicknameMessage = document.getElementById('nicknameCheckMessage');
    const emailMessage = document.getElementById('emailCheckMessage');
    const nicknameCheckBtn = document.getElementById('editNicknameCheckBtn');
    const emailCheckBtn = document.getElementById('editEmailCheckBtn');

    // 중복 확인 여부와 확인 당시 입력값 저장
    let nicknameChecked = false;
    let checkedNickname = '';

    let emailChecked = false;
    let checkedEmail = '';

    // 메시지 표시
    function showProfileMessage(element, message, type) {
        element.textContent = message;
        element.className = 'profile-edit-message ' + type;
        element.hidden = false;
    }

    // 닉네임 중복 확인
    nicknameCheckBtn.addEventListener('click', async function () {
        const nickname = editNickname.value.trim();
        nicknameMessage.hidden = true;
        if (nickname === '') {
            showProfileMessage(nicknameMessage, nicknameMessage.dataset.emptyMessage, 'error');
            return;
        }
        try {
            const response = await fetch('/members/mypage/check-nickname?nickname=' + encodeURIComponent(nickname));
            const available = await response.json();

            if (response.ok && available) {
                nicknameChecked = true;
                checkedNickname = nickname;

                showProfileMessage(nicknameMessage, nicknameMessage.dataset.successMessage, 'success');
            } else {
                nicknameChecked = false;
                showProfileMessage(nicknameMessage, nicknameMessage.dataset.errorMessage, 'error');
            }
        } catch (error) {
            console.error(error);
            nicknameChecked = false;
        }
    });

    // 이메일 중복 확인
    emailCheckBtn.addEventListener('click', async function () {
        const email = editEmail.value.trim();
        emailMessage.hidden = true;
        if (email === '') {
            showProfileMessage(emailMessage, emailMessage.dataset.emptyMessage, 'error');
            return;
        }
        try {
            const response = await fetch('/members/mypage/check-email?email=' + encodeURIComponent(email));
            const available = await response.json();

            if (response.ok && available) {
                emailChecked = true;
                checkedEmail = email;
                showProfileMessage(emailMessage, emailMessage.dataset.successMessage, 'success');
            } else {
                emailChecked = false;
                showProfileMessage(emailMessage, emailMessage.dataset.errorMessage, 'error');
            }
        } catch (error) {
            console.error(error);
            emailChecked = false;
        }
    });

    // 닉네임 변경 시 중복 확인 상태 초기화
    editNickname.addEventListener('input', function () {
        nicknameChecked = false;
        checkedNickname = '';
        nicknameMessage.hidden = true;
    });

    // 이메일 변경 시 중복 확인 상태 초기화
    editEmail.addEventListener('input', function () {
        emailChecked = false;
        checkedEmail = '';
        emailMessage.hidden = true;
    });

    // 프로필 수정 제출
    profileEditForm.addEventListener('submit', async function (event) {
        event.preventDefault();

        // 중복 확인 여부 검사
        if (!nicknameChecked || checkedNickname !== editNickname.value.trim()) {
            showProfileMessage(nicknameMessage, nicknameMessage.dataset.errorMessage, 'error');
            return;
        }

        if (!emailChecked || checkedEmail !== editEmail.value.trim()) {
            showProfileMessage(emailMessage, emailMessage.dataset.errorMessage, 'error');
            return;
        }

        // 비밀번호 일치 여부 검사
        if (!checkPasswordMatch()) {
            return;
        }

        try {
            // CSRF 토큰 가져오기
            const csrfToken = document.querySelector('meta[name="_csrf"]').content;
            const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;
            const formData = new FormData(profileEditForm);
            const response = await fetch(profileEditForm.action, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                    [csrfHeader]: csrfToken
                },
                body: new URLSearchParams(formData)
            });
            const result = await response.json();

            if (response.ok && result.success) {
                // 수정 완료 후 최신 회원 정보 반영
                window.location.reload();
            } else {
                console.error('프로필 수정 실패:', result);
            }
        } catch (error) {
            console.error('프로필 수정 중 오류:', error);
        }
    });
}


// 회원 탈퇴
const withdrawForm = document.getElementById('withdrawForm');

if (withdrawForm) {
    const withdrawPassword = document.getElementById('withdrawPassword');
    const withdrawAgree = document.getElementById('withdrawAgree');
    const withdrawMessage = document.getElementById('withdrawMessage');

    withdrawForm.addEventListener('submit', async function(event) {
        event.preventDefault();
        // 이전 메시지 초기화
        withdrawMessage.hidden = true;
        withdrawMessage.textContent = '';
        // 비밀번호 입력 확인
        if (withdrawPassword.value.trim() === '') {
            withdrawMessage.textContent = withdrawMessage.dataset.emptyError;
            withdrawMessage.hidden = false;
            return;
        }
        // 탈퇴 동의 확인
        if (!withdrawAgree.checked) {
            withdrawMessage.textContent = withdrawAgree.nextElementSibling.textContent;
            withdrawMessage.hidden = false;
            return;
        }
        // 최종 탈퇴 확인
        if (!confirm(withdrawForm.dataset.confirmMessage)) {
            return;
        }
        try {
            // CSRF 토큰 가져오기
            const csrfToken = document.querySelector('meta[name="_csrf"]').content;
            const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;
            const formData = new FormData(withdrawForm);
            // 서버에 탈퇴 요청
            const response = await fetch(withdrawForm.action, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                    [csrfHeader]: csrfToken
                },
                body: new URLSearchParams(formData)
            });

            const result = await response.json();

            if (response.ok && result.success) {
                alert(withdrawForm.dataset.successMessage);

                // 로그인 페이지로 이동
                window.location.href = '/members/login';
            } else if (result.message === 'password') {
                withdrawMessage.textContent = withdrawMessage.dataset.passwordError;
                withdrawMessage.hidden = false;
            } else {
                withdrawMessage.textContent = withdrawMessage.dataset.serverError;
                withdrawMessage.hidden = false;
            }

        } catch (error) {
            console.error('회원 탈퇴 중 오류:', error);

            withdrawMessage.textContent = withdrawMessage.dataset.serverError;
            withdrawMessage.hidden = false;
        }
    });

    // 탈퇴 모달이 닫힐 때 입력값 초기화
    const withdrawModal = document.getElementById('withdrawModal');

    withdrawModal.addEventListener('hidden.bs.modal', function() {
        withdrawPassword.value = '';
        withdrawAgree.checked = false;

        withdrawMessage.textContent = '';
        withdrawMessage.hidden = true;
    });
}