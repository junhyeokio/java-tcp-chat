# Java TCP 채팅 · 전체 메시지와 귓속말

여러 사용자가 한 채팅방에 접속해 대화하거나 특정 사용자에게만 메시지를 보낼 수 있는 Java 소켓 프로젝트입니다. 클라이언트 화면은 Swing으로 구현했습니다.

[서버](ChatServer.java) · [클라이언트](ChatClient.java) · [사용자 관리](UserManager.java) · [사용자 정보 구조](User.java)

## 메시지가 전달되는 방식

서버는 접속한 사용자마다 소켓을 맡을 작업을 스레드 풀에 배정합니다. 로그인에 성공하면 사용자 ID와 출력 스트림을 `clientMap`에 등록합니다.

| 동작 | 서버 처리 |
|---|---|
| 전체 메시지 | 접속 중인 모든 사용자에게 발신자 ID와 메시지를 전달합니다. |
| 귓속말 | 대상 ID의 출력 스트림을 찾아 메시지를 전달하고 발신자에게도 전송 내역을 보여 줍니다. |
| 없는 ID로 귓속말 | 발신자에게 해당 사용자를 찾지 못했다고 알립니다. |
| 접속 종료 | 접속 목록에서 ID를 제거하고 남은 사용자에게 퇴장을 알립니다. |

## 로컬에서 실행하기

JDK 21과 그래픽 화면을 사용할 수 있는 환경을 기준으로 합니다. PowerShell에서 아래 명령으로 컴파일합니다.

```powershell
git clone https://github.com/junhyeokio/chat_and_whisper.git
cd chat_and_whisper
javac -encoding UTF-8 -d out ChatClient.java ChatServer.java User.java UserManager.java
```

**서버**는 새 임시 폴더에서 시작합니다. 이 폴더에 테스트용 회원 정보가 저장됩니다.

```powershell
$classes = (Resolve-Path .\out).Path
$runDir = New-Item -ItemType Directory -Path (Join-Path $env:TEMP ([guid]::NewGuid().ToString()))
Set-Location $runDir.FullName
java -cp $classes chat.ChatServer
```

**클라이언트**는 저장소 루트에서 새 터미널을 열어 실행합니다. 아래 명령은 `out`에서 클라이언트를 시작합니다. 실행 폴더에 별도 접속 설정이 없으면 `localhost:9999`에 연결합니다.

```powershell
Set-Location .\out
java -cp . chat.ChatClient
```

## 세 명으로 확인하는 방법

1. 클라이언트 창을 세 개 열고 각각 **Click here to register**를 누릅니다. 예시 ID는 `demoA`, `demoB`, `demoC`입니다. 실습용 정보만 입력하고 각 계정으로 로그인합니다.
2. `demoA`가 일반 메시지를 보내면 세 창에 모두 표시됩니다.
3. `demoA`가 **To**에 `demoB`를 입력하고 **Whisper**를 선택해 메시지를 보내면 A와 B만 메시지를 확인할 수 있습니다.
4. **Whisper**를 해제하고 `/quit`을 보내면 서버에서 접속을 종료합니다.

등록 정보는 서버의 작업 폴더에 `user_info.dat`로 저장됩니다. 이 예제는 로컬 통신 실습용입니다. 실제 계정 정보는 사용하지 말고 실행 중 생성된 데이터를 커밋하지 마세요.
