const profileSelectBtn = document.getElementById('profileSelectBtn');
const profilePreview = document.getElementById('profilePreview');
const profileImage = document.getElementById('profileImage');

profileSelectBtn.addEventListener('click', function() {
    // 선택된 프로필 이미지 가져오기
    const selectedImage = document.querySelector('input[name="profileImage"]:checked');

    // 미리보기 이미지 변경
    profilePreview.src = '/images/profiles/' + selectedImage.value;

    // 실제 전송할 이미지 파일명 변경
    profileImage.value = selectedImage.value;

    // 모달 닫기
    const profileModal = document.getElementById('profileModal');
    bootstrap.Modal.getOrCreateInstance(profileModal).hide();
})


// 아이디 중복 확인
const userIdInput = document.getElementById('userId');
const userIdCheckBtn = document.getElementById('userIdCheckBtn');
const userIdMessage = document.getElementById('userIdMessage');

let isUserIdChecked = false;
let checkedUserId = '';

userIdCheckBtn.addEventListener('click', function () {
    const userId = userIdInput.value.trim();

    if(userId === '') {
        userIdMessage.textContent = '아이디를 입력해 주세요.';
        isUserIdChecked = false;
        checkedUserId = '';
        return;
    }

    fetch(userIdCheckBtn.dataset.checkUrl + '?userId=' + encodeURIComponent(userId))
        .then(response => response.json())
        .then(isAvailable => {
            // 요청 당시 아이디와 현재 입력값이 다르면 무시
            if(userId !== userIdInput.value.trim()) {
                return;
            }

            if (isAvailable) {
                userIdMessage.textContent = '사용할 수 있는 아이디입니다.';
                userIdMessage.className = 'signup-message success';
                isUserIdChecked = true;
                checkedUserId = userId;
            } else {
                userIdMessage.textContent = '이미 사용 중인 아이디입니다.';
                userIdMessage.className = 'signup-message error';
                isUserIdChecked = false;
                checkedUserId = '';
            }
        })
        .catch(error => {
            console.error('아이디 중복 확인 오류:', error);
            isUserIdChecked = false;
            checkedUserId = '';
        });
});

// 아이디 입력값 변경 시 중복 확인 상태 초기화
userIdInput.addEventListener('input',function() {
    isUserIdChecked = false;
    checkedUserId = '';
    userIdMessage.textContent = '';
});


// 닉네임 중복 확인
const nicknameInput = document.getElementById('nickname');
const nicknameCheckBtn = document.getElementById('nicknameCheckBtn');
const nicknameMessage = document.getElementById('nicknameMessage');

let isNicknameChecked = false;
let checkedNickname = '';

nicknameCheckBtn.addEventListener('click', function () {
    const nickname = nicknameInput.value.trim();

    if(nickname === '') {
        nicknameMessage.textContent = '닉네임을 입력해 주세요.';
        isNicknameChecked = false;
        checkedNickname = '';
        return;
    }
    fetch(nicknameCheckBtn.dataset.checkUrl + '?nickname=' + encodeURIComponent(nickname))
        .then(response => response.json())
        .then(isAvailable => {
            if(nickname !== nicknameInput.value.trim()) {
                return;
            }

            if (isAvailable) {
                nicknameMessage.textContent = '사용할 수 있는 닉네임입니다.';
                nicknameMessage.className = 'signup-message success';
                isNicknameChecked = true;
                checkedNickname = nickname;
            } else {
                nicknameMessage.textContent = '이미 사용 중인 닉네임입니다.';
                nicknameMessage.className = 'signup-message error';
                isNicknameChecked = false;
                checkedNickname = '';
            }
        })
        .catch(error => {
            console.error('닉네임 중복 확인 오류:', error);
            isNicknameChecked = false;
            checkedNickname = '';
        });
});

nicknameInput.addEventListener('input', function () {
    isNicknameChecked = false;
    checkedNickname = '';
    nicknameMessage.textContent = '';
});

// 비밀번호 확인
const  passwordInput = document.getElementById('password');
const  passwordConfirmInput = document.getElementById('passwordConfirm');
const  passwordMessage = document.getElementById('passwordMessage');

// 비밀번호 일치 여부 확인
function checkPassword() {
    if (passwordConfirmInput.value === '') {
        passwordMessage.textContent = '';
        passwordMessage.className = 'signup-message';
        return;
    }
    if (passwordInput.value === passwordConfirmInput.value) {
        passwordMessage.textContent = '비밀번호가 일치합니다.';
        passwordMessage.className = 'signup-message success';
    } else {
        passwordMessage.textContent = '비밀번호가 일치하지 않습니다.';
        passwordMessage.className = 'signup-message error';
    }
}

// 비밀번호 입력값 변경 시 검사
passwordInput.addEventListener('input', checkPassword);
passwordConfirmInput.addEventListener('input', checkPassword);

// 회원가입
const signupForm = document.getElementById('signupForm');

signupForm.addEventListener('submit', function (event) {
    if(!isUserIdChecked || checkedUserId !== userIdInput.value.trim()) {
        alert('아이디 중복 확인을 해 주세요.');
        userIdInput.focus();
        event.preventDefault();
        return;
    }
    if(!isNicknameChecked || checkedNickname !== nicknameInput.value.trim()) {
        alert('닉네임 중복 확인을 해 주세요.');
        nicknameInput.focus();
        event.preventDefault();
        return;
    }
    if(passwordInput.value !== passwordConfirmInput.value) {
        alert('비밀번호가 일치하지 않습니다.');
        passwordConfirmInput.focus();
        event.preventDefault();
        return;
    }
});