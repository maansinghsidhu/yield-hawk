# 개인정보 처리방침 — YieldHawk (Korean)

**시행일:** 2026년 12월 28일  
**개발사:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**지원 연락처:** maanindersinghsidhu@gmail.com  
**온라인 정책 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#yield-hawk

## 1. 로컬 우선 타당성 분석 데이터
YieldHawk는 Android Room 및 DataStore를 사용하여 부동산 딜, 수리 범위 항목 및 분석 기본설정을 기기에 로컬로 저장합니다. 핵심 계산, 2D DSCR 스트레스 테스트 및 CSV/JSON/PDF 내보내기는 계정이나 인터넷 연결 없이 100% 오프라인으로 작동합니다.

## 2. 선택적 클라우드 동기화 및 Google 로그인
설정에서 Google 로그인을 선택하는 경우(YieldHawk Pro), Firebase Authentication(테넌트 `yield-hawk-p22e8`)을 통해 인증되며 부동산 딜과 수리 범위가 클라우드 Firestore의 사용자별 격리 경로(`yield-hawk`)에 동기화됩니다. 당사는 재무 딜 데이터를 제3자와 공유하거나 판매하지 않습니다.

## 3. 선택적 Gemini AI 매물 및 입찰 분석기
**매물 분석**을 명시적으로 탭하면 붙여넣은 텍스트나 선택한 시공사 입찰 사진이 Firebase AI Logic(`gemini-2.5-flash`)을 통해 처리되어 가정 및 위험 요소만 추출됩니다.

## 4. 권한 및 광고
YieldHawk에는 타사 광고 SDK가 포함되어 있지 않으며 민감한 런타임 권한을 요청하지 않습니다(계약서 사진 첨부 시 안드로이드 사진 선택기 사용).

## 5. 데이터 삭제
앱 내에서 개별 딜을 삭제하거나 안드로이드 저장소를 지우거나 `maanindersinghsidhu@gmail.com`으로 이메일을 보내 클라우드 데이터 삭제를 요청할 수 있습니다.
