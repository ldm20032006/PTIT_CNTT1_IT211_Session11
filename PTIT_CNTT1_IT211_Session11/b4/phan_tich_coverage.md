- Phân tích Line Coverage và Branch Coverage trong kiểm thử phần mềm
Bối cảnh

- Trong dự án Hệ thống Quản lý Đơn hàng, đội phát triển báo cáo rằng bộ test hiện tại đạt khoảng 90% Line Coverage. Đây là một tín hiệu tích cực vì phần lớn mã nguồn đã được thực thi khi chạy test. Tuy nhiên, trên môi trường staging vẫn liên tục xuất hiện các lỗi nghiệp vụ như:

+ Thanh toán lại đơn hàng đã thanh toán.
+ Áp dụng giảm giá sai điều kiện.
+ Không xử lý đúng khi danh sách sản phẩm rỗng.
+ Không rollback trạng thái khi thanh toán thất bại.

- Điều này cho thấy việc đạt Line Coverage cao chưa đủ để khẳng định hệ thống đã được kiểm thử toàn diện. Để giảm số lượng bug logic và đáp ứng mục tiêu chất lượng của dự án, nhóm QA cần quan tâm nhiều hơn tới Branch Coverage.

1. Vì sao Line Coverage cao vẫn có thể còn bug logic?

- Line Coverage chỉ đo: Bao nhiêu dòng code đã được chạy khi thực thi test.

- Điều này đồng nghĩa với việc:

+ Test chỉ cần chạy qua dòng code là đã được tính coverage.
+ Không quan tâm điều kiện nghiệp vụ đúng hay sai.
+ Không đảm bảo mọi hướng xử lý đều được kiểm thử.

- Ví dụ:

if (user.isVip()) {
discount = 20;
}

- Một test với khách VIP sẽ chạy qua dòng if và dòng gán discount = 20, khiến coverage tăng lên.

Nhưng nếu chưa có test cho:

user.isVip() == false

thì hệ thống vẫn có thể tồn tại lỗi:

Khách thường vẫn được giảm giá.
Giá trị mặc định bị sai.
Điều kiện logic bị viết nhầm.

Như vậy:

Code đã chạy.
Coverage cao.
Nhưng logic nghiệp vụ vẫn chưa được xác minh đầy đủ.

Đây là lý do nhiều dự án đạt coverage đẹp nhưng vẫn có bug trên staging hoặc production.

2. Sự khác nhau giữa Line Coverage và Branch Coverage
   Line Coverage

Line Coverage đo số dòng code được thực thi.

Ví dụ:

if (score >= 50) {
result = "PASS";
}

Nếu test đi vào hàm và chạy tới câu lệnh if, công cụ coverage có thể đánh dấu dòng này là đã được thực thi.

Line Coverage tập trung vào:

Dòng code.
Mức độ thực thi mã nguồn.
Ưu điểm
Dễ đo lường.
Tăng coverage nhanh.
Giúp phát hiện code chưa từng được chạy.
Hạn chế
Không đảm bảo mọi điều kiện đã được kiểm thử.
Không phát hiện được thiếu test cho nhánh thất bại.
Dễ tạo “coverage ảo”.
Branch Coverage

Branch Coverage đo số lượng nhánh logic đã được kiểm thử.

Ví dụ:

if (score >= 50)

sẽ có:

Nhánh true
Nhánh false

Một test chỉ đi vào nhánh true thì Branch Coverage chưa đạt 100%.

Branch Coverage tập trung vào:

Đường đi logic.
Các hướng xử lý nghiệp vụ.
Bao gồm
if/else
switch/case
try/catch
for/while
Điều kiện &&, ||
Ưu điểm
Phát hiện thiếu test logic.
Giảm bug nghiệp vụ.
Kiểm tra đầy đủ các trạng thái hệ thống.
Hạn chế
Viết test phức tạp hơn.
Tốn thời gian hơn Line Coverage.
3. Vì sao Branch Coverage quan trọng hơn trong hệ thống nghiệp vụ?

Trong thực tế, phần lớn bug không xuất phát từ việc:

“Dòng code chưa được chạy”

mà xuất phát từ:

“Một nhánh xử lý chưa từng được kiểm thử”.

Trong hệ thống quản lý đơn hàng, các lỗi thường nằm ở:

Điều kiện thanh toán.
Điều kiện giảm giá.
Kiểm tra trạng thái đơn hàng.
Xử lý exception.
Validation dữ liệu.

Ví dụ:

if (order.isCancelled() || order.isPaid())

Nếu chỉ test trường hợp hợp lệ:

false || false

thì chưa kiểm tra:

true || false
false || true

Developer có thể viết nhầm:

&&

thay vì:

||

và bug sẽ lọt qua toàn bộ bộ test hiện tại.

Branch Coverage giúp phát hiện chính xác những lỗ hổng như vậy.

4. Ví dụ minh họa
   Ví dụ 1 — Giảm giá đơn hàng
   Code nghiệp vụ
   public int calculateDiscount(Order order) {
   int discount = 0;

   if (order.getTotalAmount() >= 1000000) {
   discount = 100000;
   }

   return discount;
   }
   Test hiện tại
   @Test
   void shouldApplyDiscount() {
   Order order = new Order(1500000);

   int result = calculateDiscount(order);

   assertEquals(100000, result);
   }

Test này chỉ kiểm tra:

order.getTotalAmount() >= 1000000

Nghĩa là:

Nhánh true được kiểm thử.
Nhánh false chưa được kiểm thử.

Line Coverage có thể gần như đạt tối đa, nhưng logic vẫn chưa đầy đủ.

Test còn thiếu
@Test
void shouldNotApplyDiscount() {
Order order = new Order(500000);

    int result = calculateDiscount(order);

    assertEquals(0, result);
}

Branch Coverage sẽ giúp phát hiện thiếu nhánh này.

Ví dụ 2 — Thanh toán đơn hàng
Code nghiệp vụ
public String payOrder(Order order) {

    if (order.isCancelled() || order.isPaid()) {
        return "Cannot pay order";
    }

    order.markAsPaid();

    return "Success";
}
Test hiện tại
@Test
void shouldPaySuccessfully() {

    Order order = new Order();
    order.setCancelled(false);
    order.setPaid(false);

    String result = payOrder(order);

    assertEquals("Success", result);
}

Test này chỉ kiểm tra luồng thành công.

Các trường hợp còn thiếu
Đơn hàng đã hủy
@Test
void shouldRejectCancelledOrder() {

    Order order = new Order();
    order.setCancelled(true);

    String result = payOrder(order);

    assertEquals("Cannot pay order", result);
}
Đơn hàng đã thanh toán
@Test
void shouldRejectPaidOrder() {

    Order order = new Order();
    order.setPaid(true);

    String result = payOrder(order);

    assertEquals("Cannot pay order", result);
}

Nếu developer viết sai:

if (order.isCancelled() && order.isPaid())

thì:

Đơn hàng đã hủy nhưng chưa thanh toán vẫn được phép thanh toán.
Đây là lỗi logic nghiêm trọng.
Line Coverage vẫn có thể rất cao.
Nhưng Branch Coverage sẽ chỉ ra thiếu nhánh kiểm thử.
5. Vai trò của Branch Coverage trong việc giảm bug staging

Đối với dự án quản lý đơn hàng, chỉ theo dõi Line Coverage là chưa đủ.

Branch Coverage giúp:

Kiểm tra đầy đủ luồng thành công và thất bại.
Đảm bảo mọi trạng thái nghiệp vụ được xác minh.
Giảm nguy cơ thiếu test điều kiện biên.
Phát hiện sớm lỗi logic trước khi deploy.

Đặc biệt hiệu quả với:

Logic thanh toán.
Kiểm tra trạng thái.
Phân quyền.
Validation dữ liệu.
Xử lý ngoại lệ.

Nhờ đó:

Chất lượng test phản ánh đúng chất lượng hệ thống.
Giảm bug lọt lên staging.
Hỗ trợ mục tiêu dưới 2 lỗi nghiêm trọng mỗi tháng.
6. Kết luận

Line Coverage là chỉ số cần thiết nhưng chưa đủ để đánh giá chất lượng kiểm thử.

Một hệ thống có thể:

Đạt 90% Line Coverage.
Nhưng vẫn tồn tại nhiều lỗi logic nghiêm trọng.

Nguyên nhân là vì:

Coverage chỉ cho biết code đã được chạy.
Không đảm bảo mọi nhánh nghiệp vụ đã được xác minh.

Trong khi đó, Branch Coverage tập trung vào:

Các đường đi logic.
Các trường hợp thành công và thất bại.
Điều kiện biên.
Ngoại lệ.

Vì vậy, để nâng cao chất lượng bộ test và giảm bug trên staging, dự án cần kết hợp:

Line Coverage → đảm bảo code được thực thi.
Branch Coverage → đảm bảo logic được kiểm thử đầy đủ.

Sự kết hợp này sẽ giúp bộ test phản ánh chính xác hơn độ ổn định thực tế của hệ thống và hỗ trợ phát hiện bug sớm ngay từ giai đoạn phát triển.