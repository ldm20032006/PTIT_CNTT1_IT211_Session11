# Bao cao chien luoc kiem thu cho Booking Microservices

## 1. Boi canh he thong

He thong dat lich hen duoc xay dung theo kien truc microservices, bao gom cac dich vu chinh:

- `UserService`: quan ly nguoi dung, thong tin ca nhan, tai khoan, xac thuc.
- `BookingService`: xu ly nghiep vu dat lich, huy lich, kiem tra trung lich.
- `NotificationService`: gui thong bao qua email, SMS hoac cac kenh khac.

Moi service co database rieng va giao tiep voi nhau thong qua REST API. Dieu nay giup he thong de mo rong, de trien khai doc lap, nhung cung lam tang do phuc tap trong kiem thu.

Muc tieu coverage cua moi service:

- Line coverage toi thieu: 80%.
- Branch coverage toi thieu: 70%.

## 2. Phan 1 - Phan tich logic

### 2.1. Thach thuc kiem thu trong kien truc microservices

So voi kien truc monolithic, microservices mang lai nhieu thach thuc kiem thu hon vi he thong bi chia thanh nhieu service doc lap. Moi service co codebase, database, API, cau hinh va vong doi trien khai rieng.

#### 2.1.1. Giao tiep giua cac service de phat sinh loi

Trong monolithic, cac module thuong goi nhau truc tiep trong cung tien trinh. Neu mot ham thay doi tham so hoac kieu du lieu, loi thuong duoc phat hien ngay khi bien dich hoac khi chay unit test.

Trong microservices, cac service giao tiep qua REST API. Vi vay, cac loi co the xuat hien o nhieu diem:

- Sai duong dan API.
- Sai HTTP method.
- Sai request body hoac response body.
- Sai HTTP status code.
- Loi serialize/deserialize JSON.
- Timeout mang.
- Service phu thuoc khong san sang.
- Thay doi API cua provider lam hong consumer.

Vi du: `BookingService` goi `UserService` de kiem tra nguoi dung co ton tai hay khong. Neu `UserService` thay doi response tu `userId` thanh `id`, unit test cua tung service co the van pass, nhung khi tich hop that thi `BookingService` co the bi loi.

#### 2.1.2. Moi service co database rieng

Trong monolithic, toan bo he thong thuong dung chung database, nen viec test transaction va truy van du lieu tap trung hon.

Trong microservices, moi service co database rieng. Dieu nay tao ra cac van de:

- Du lieu bi phan tan.
- Khong the dung transaction cuc bo de dam bao tinh nhat quan tren toan he thong.
- Can xu ly tinh huong du lieu giua cac service chua dong bo.
- Can kiem thu retry, compensation, idempotency va failure handling.

Vi du: `BookingService` da tao lich thanh cong nhung `NotificationService` gui thong bao that bai. He thong can co cach xu ly loi nay ma khong lam mat thong tin booking.

#### 2.1.3. Trien khai doc lap lam tang nguy co khong tuong thich

Moi service co the duoc deploy doc lap. Mot service co the dang o phien ban moi trong khi service khac van o phien ban cu. Neu khong co contract testing, viec thay doi API cua mot service co the lam hong service khac.

Vi du:

- `UserService` bo di field `email`.
- `BookingService` van can field `email` de hien thi thong tin booking.
- Unit test cua `UserService` co the van pass vi logic noi bo khong sai.
- He thong that bai khi `BookingService` goi API that.

#### 2.1.4. Kho tai hien loi tich hop

Nhieu loi chi xuat hien khi cac service chay cung nhau:

- Sai cau hinh URL giua services.
- Sai profile moi truong.
- Database migration chua chay.
- Token xac thuc khong hop le.
- Service tra response cham hon timeout cua consumer.
- Loi mapping DTO giua request va response.

Nhung loi nay thuong khong the phat hien bang unit test thuan tuy.

#### 2.1.5. Debug va quan sat he thong phuc tap hon

Mot request dat lich co the di qua nhieu service:

1. Frontend goi `BookingService`.
2. `BookingService` goi `UserService` de kiem tra nguoi dung.
3. `BookingService` ghi du lieu booking vao database rieng.
4. `BookingService` goi hoac gui event sang `NotificationService`.
5. `NotificationService` gui email/SMS.

Khi co loi, doi ngu phai kiem tra log, trace, database va response cua nhieu service khac nhau. Neu khong co chien luoc kiem thu va quan sat tot, viec tim loi se mat nhieu thoi gian.

### 2.2. Vi sao chi dua vao Unit Test la chua du

Unit Test rat quan trong, nhung chi kiem tra mot don vi code trong dieu kien co lap. Unit Test thuong mock database, mock API ngoai va mock cac dependency khac. Vi vay, Unit Test khong dam bao duoc cac yeu to sau:

- API giua cac service con tuong thich hay khong.
- Cau hinh ket noi database that co dung khong.
- Entity mapping va migration co hoat dong khong.
- REST endpoint co nhan va tra JSON dung contract khong.
- Timeout, retry va fallback co hoat dong dung khong.
- Luong nghiep vu xuyen nhieu service co thanh cong khong.
- Mot service deploy phien ban moi co lam hong service khac khong.

Do do, Unit Test chi la tang nen tang. Voi microservices, can bo sung:

- Integration Test de kiem tra database, REST endpoint va ha tang that hoac gan that.
- Contract Test de dam bao service provider va consumer khong pha vo API cua nhau.
- End-to-End Test de xac minh cac luong nghiep vu quan trong cua toan he thong.

## 3. Phan 2 - Chien luoc kiem thu toan dien

## 3.1. Mo hinh kiem thu

He thong nen ap dung mo hinh Test Pyramid phu hop voi microservices:

| Tang kiem thu | Ty le uoc tinh | Muc tieu |
| --- | ---: | --- |
| Unit Test | 60-70% | Kiem tra logic noi bo nhanh, on dinh, chi phi thap |
| Integration / Slice / Contract Test | 20-30% | Kiem tra database, REST API, repository, service boundary va contract |
| End-to-End Test | 5-10% | Kiem tra cac luong nghiep vu quan trong xuyen nhieu service |

### Ly do lua chon

Unit Test chiem ty le lon nhat vi chay nhanh, de viet, de bao tri va cho phan hoi nhanh trong qua trinh phat trien.

Integration Test va Contract Test rat quan trong trong microservices vi loi thuong nam o ranh gioi giua cac thanh phan: database, REST API, serialization, network va contract giua services.

End-to-End Test chi nen chiem ty le nho vi chay cham, ton tai nguyen, kho debug va de bi flaky. Tuy nhien, van bat buoc can co E2E cho cac luong nghiep vu cot loi.

### Cac luong E2E uu tien

- Dang ky hoac tao nguoi dung.
- Nguoi dung tao lich hen thanh cong.
- Khong cho dat lich neu slot da bi chiem.
- Huy booking va gui thong bao.
- Tao booking that bai khi user khong ton tai.
- He thong tra loi co kiem soat khi `NotificationService` tam thoi khong kha dung.

## 3.2. Cong cu va ky thuat

### 3.2.1. Unit Test

Cong cu de xuat:

- JUnit 5: framework chinh de viet test.
- Mockito: mock repository, client API hoac dependency.
- AssertJ: viet assertion ro rang, de doc.

Pham vi test:

- Logic kiem tra trung lich trong `BookingService`.
- Validate email, so dien thoai trong `UserService`.
- Tao noi dung email/SMS trong `NotificationService`.
- Xu ly trang thai booking: `PENDING`, `CONFIRMED`, `CANCELLED`.
- Xu ly cac truong hop loi nghiep vu: user khong ton tai, slot khong hop le, lich o qua khu.

### 3.2.2. Slice Test

Slice Test giup kiem tra tung lop cua ung dung Spring ma khong can khoi dong toan bo application context.

Cong cu de xuat:

- `@WebMvcTest`: kiem tra controller, request mapping, validation va HTTP status.
- `MockMvc`: goi endpoint controller trong moi truong test.
- `@DataJpaTest`: kiem tra repository, entity mapping va cau lenh query.

Vi du:

- `BookingController` tra ve `400 Bad Request` khi thieu `startTime`.
- `UserController` tra ve `404 Not Found` khi user khong ton tai.
- `BookingRepository` tim booking theo `userId` va khoang thoi gian.
- Validation khong cho phep dat lich trong qua khu.

### 3.2.3. Integration Test

Integration Test kiem tra service voi cac thanh phan that hoac gan that.

Cong cu de xuat:

- Spring Boot `@SpringBootTest`: khoi dong application context day du.
- Testcontainers: chay database that nhu PostgreSQL, MySQL, Redis trong container.
- REST Assured: goi REST API that va kiem tra response.
- WireMock: mock cac service phu thuoc ben ngoai.

Vi du:

- `BookingService` chay voi PostgreSQL Testcontainer.
- Tao booking qua REST API va kiem tra du lieu duoc ghi vao database.
- Mock `UserService` bang WireMock de tra ve user hop le hoac khong hop le.
- Kiem tra timeout khi `UserService` khong phan hoi.
- Kiem tra retry/fallback khi `NotificationService` gap loi.

### 3.2.4. Contract Test

Contract Test dam bao giao tiep giua service consumer va service provider khong bi pha vo.

Cong cu de xuat:

- Pact cho Consumer-driven Contract Testing.
- OpenAPI schema validation neu he thong quan ly API bang Swagger/OpenAPI.

Cach ap dung:

- `BookingService` la consumer cua `UserService`.
- `BookingService` dinh nghia contract cho endpoint `GET /users/{id}`.
- `UserService` phai verify contract trong pipeline truoc khi duoc deploy.
- Neu `UserService` thay doi response lam hong `BookingService`, pipeline phai fail.

Vi du contract can kiem tra:

- Endpoint ton tai.
- HTTP method dung.
- HTTP status dung.
- Cac field bat buoc trong response con ton tai.
- Kieu du lieu cua field khong bi thay doi.

### 3.2.5. End-to-End Test

End-to-End Test kiem tra toan bo luong nghiep vu voi nhieu service chay cung nhau.

Cong cu de xuat:

- REST Assured cho E2E o tang API.
- Cypress neu he thong co frontend web.
- Selenium neu can kiem thu trinh duyet da moi truong.
- Docker Compose hoac Kubernetes namespace tam thoi de dung toan bo he thong.

Vi du luong E2E:

1. Tao user.
2. Dang nhap va lay token.
3. Tao booking.
4. Kiem tra booking duoc luu.
5. Kiem tra notification duoc tao hoac gui.
6. Huy booking.
7. Kiem tra trang thai booking va notification sau khi huy.

## 3.3. Chien luoc Testing Coverage voi JaCoCo

Moi microservice can cau hinh JaCoCo rieng de do coverage doc lap. Khong nen chi do coverage tong cua ca repository, vi mot service co coverage cao co the che lap service khac co coverage thap.

Nguong toi thieu:

- Line coverage: 80%.
- Branch coverage: 70%.

### Cach thiet lap Quality Gates

Trong moi service, cau hinh JaCoCo de:

- Sinh coverage report sau khi chay test.
- Kiem tra nguong coverage toi thieu.
- Lam fail build neu khong dat nguong.
- Tich hop report vao CI/CD.
- Co the day report len SonarQube hoac Codecov neu can theo doi lau dai.

### Nguyen tac loai tru coverage

Co the loai tru cac thanh phan it gia tri kiem thu:

- DTO chi gom field va getter/setter.
- Generated code.
- Class cau hinh don gian.
- Main application class.

Khong nen loai tru:

- Service layer.
- Controller co validation hoac mapping logic.
- Mapper phuc tap.
- Validator.
- Exception handler.
- Repository query tuy bien.

### Ly do can Quality Gates

Quality Gates giup:

- Ngan coverage giam dan theo thoi gian.
- Bat buoc thay doi nghiep vu phai co test tuong ung.
- Phat hien cac nhanh logic chua duoc kiem thu.
- Tao tieu chuan chat luong thong nhat giua cac team.
- Giam rui ro khi startup phat trien nhanh va deploy lien tuc.

Can luu y: coverage cao khong dong nghia voi chat luong test cao. Test phai kiem tra dung behavior, edge case va failure scenario.

## 3.4. Giai phap kiem thu giao tiep giua cac services

### 3.4.1. Integration Test voi Testcontainers va WireMock

Khi test mot service, nen chay database that bang Testcontainers va mock cac service phu thuoc bang WireMock.

Vi du voi `BookingService`:

- Chay PostgreSQL bang Testcontainers.
- Mock `UserService` bang WireMock.
- Goi API tao booking bang REST Assured.
- Kiem tra booking duoc luu dung vao database.

Test case can co:

- User ton tai, tao booking thanh cong.
- User khong ton tai, tao booking that bai.
- Slot da bi chiem, tra ve loi nghiep vu.
- `UserService` timeout, `BookingService` retry hoac tra loi co kiem soat.
- `NotificationService` loi, booking van duoc xu ly theo chinh sach da thiet ke.

### 3.4.2. Consumer-driven Contract Testing voi Pact

Pact giup consumer mo ta ky vong ve API cua provider.

Vi du:

- `BookingService` can `UserService` cung cap `GET /users/{id}`.
- Response can co `id`, `email`, `fullName`, `status`.
- `UserService` phai verify contract nay trong pipeline.

Loi ich:

- Phat hien breaking change som.
- Khong can chay toan bo he thong cho moi pull request.
- Phu hop voi cac team phat trien doc lap.
- Giam phu thuoc vao E2E test nang va cham.

### 3.4.3. End-to-End Test co chon loc

E2E Test nen chi tap trung vao cac luong nghiep vu quan trong nhat.

Vi du:

- User tao booking thanh cong va nhan thong bao.
- Booking trung slot bi tu choi.
- Huy booking va gui notification.
- Service phu thuoc gap loi nhung he thong tra response ro rang.

Khong nen dua qua nhieu logic chi tiet vao E2E Test vi tang chi phi bao tri va lam pipeline cham.

## 3.5. Tich hop vao CI/CD

### 3.5.1. Pull Request Pipeline

Chay khi developer tao pull request.

Bao gom:

- Build tung service.
- Chay static analysis neu co: Checkstyle, SpotBugs, SonarQube.
- Chay Unit Test.
- Chay Slice Test.
- Chay JaCoCo coverage check.
- Chay contract test phia consumer.
- Verify provider contract neu service la provider.

Muc tieu cua giai doan nay la phan hoi nhanh, giup developer phat hien loi som truoc khi merge.

### 3.5.2. Integration Pipeline

Chay sau khi PR pass hoac truoc khi merge vao branch chinh.

Bao gom:

- Integration Test voi Testcontainers.
- REST API test bang REST Assured.
- Kiem tra database migration bang Flyway hoac Liquibase neu he thong co dung.
- Kiem tra contract/OpenAPI compatibility.

### 3.5.3. Staging Deployment Pipeline

Sau khi merge vao branch chinh:

- Build Docker image cho tung service.
- Deploy len staging hoac ephemeral environment.
- Chay smoke test.
- Chay E2E test cho cac luong quan trong.
- Kiem tra health check, log va metrics co ban.

### 3.5.4. Production Gate

Truoc khi deploy production:

- Tat ca test bat buoc phai pass.
- Coverage dat nguong toi thieu.
- Contract verification pass.
- Smoke test staging pass.
- Co kha nang rollback khi deploy loi.

### 3.5.5. Nightly Pipeline

Chay dinh ky hang dem:

- Full E2E regression.
- Performance test co ban.
- Resilience test: timeout, retry, service unavailable.
- Security scan neu co.

## 4. Ket luan

Voi he thong Booking microservices, chien luoc kiem thu can ket hop nhieu tang. Unit Test giup kiem tra logic nhanh va on dinh, nhung khong du de dam bao chat luong toan he thong. Integration Test, Contract Test va End-to-End Test la bat buoc de phat hien loi tai ranh gioi giua cac service, database va API.

JaCoCo can duoc cau hinh nhu Quality Gate cho tung microservice voi muc tieu 80% line coverage va 70% branch coverage. CI/CD phai tu dong hoa qua trinh build, test, coverage check, contract verification va E2E smoke test de dam bao he thong co the phat trien nhanh nhung van giu duoc chat luong.
