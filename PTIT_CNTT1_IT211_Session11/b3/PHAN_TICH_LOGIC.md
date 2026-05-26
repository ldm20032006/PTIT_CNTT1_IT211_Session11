# Phần 1 - Phân tích logic ShoppingCartService

## Kịch bản phức tạp

Người dùng A mở trang chi tiết sản phẩm X. Tại thời điểm này, sản phẩm X có:

- `productId = 10`
- giá hiện hành: `100.000`
- tồn kho: `8`

Người dùng A thêm sản phẩm X vào giỏ với số lượng `5`. `ShoppingCartService.addProductToCart()` cần đọc sản phẩm từ `ProductRepository`, kiểm tra `5 <= 8`, tạo hoặc lấy giỏ hàng của A từ `CartRepository`, thêm `CartItem(productId=10, quantity=5, unitPrice=100.000)`, tính lại tổng tiền và lưu giỏ.

Ngay sau đó, người dùng B đặt mua thành công `3` sản phẩm X. Tồn kho hiện hành của X giảm từ `8` xuống `5`. Trong lúc đó, trang giỏ hàng của A vẫn đang hiển thị dữ liệu cũ. A tiếp tục cập nhật số lượng sản phẩm X từ `5` lên `7`.

## Điểm có thể gây lỗi

Nếu `ShoppingCartService.updateProductQuantity()` chỉ dựa vào số lượng đang có trong giỏ của A mà không đọc lại tồn kho hiện hành từ `ProductRepository`, service có thể cho phép A cập nhật lên `7` dù tồn kho thật chỉ còn `5`. Hậu quả là hệ thống bán vượt tồn kho, gây lỗi ở bước checkout, hoặc tệ hơn là tạo đơn hàng không thể fulfillment.

Nếu service kiểm tồn kho bằng phép cộng sai, ví dụ lấy số lượng tăng thêm `2` thay vì số lượng cuối cùng `7`, service sẽ kết luận `2 <= 5` và cho cập nhật. Quy tắc đúng khi update là kiểm tra số lượng sau cập nhật, không phải phần chênh lệch.

Nếu service không chặn số lượng `0` hoặc âm, A có thể cập nhật item thành `0`, `-1`, hoặc một giá trị không hợp lệ. Điều này làm tổng tiền bị sai, tạo subtotal âm, hoặc biến thao tác update thành thao tác xóa không tường minh.

Nếu giá sản phẩm X thay đổi trong lúc A đang giữ giỏ hàng, ví dụ tăng từ `100.000` lên `120.000`, service không được tiếp tục tính tổng theo giá cũ đã lưu trong `CartItem`. Khi A thêm hoặc cập nhật item, `unitPrice` và `totalAmount` cần phản ánh giá hiện hành từ `Product`.

Nếu sản phẩm X bị xóa khỏi hệ thống sau khi đã nằm trong giỏ của A, các thao tác cần phân biệt rõ:

- Cập nhật số lượng phải bị từ chối vì không còn product hợp lệ để kiểm giá và tồn kho.
- Xóa khỏi giỏ phải vẫn thực hiện được, vì người dùng cần dọn item stale ra khỏi giỏ. Việc `productRepository.findById()` trả về `Optional.empty()` không nên làm thao tác remove thất bại.

Nếu `CartRepository.findByUserId()` trả về rỗng khi A thêm sản phẩm lần đầu, service cần tự tạo giỏ mới. Nếu không, người dùng mới sẽ không thể thêm sản phẩm và nhận lỗi không rõ ràng.

## Hành vi mong muốn

Trong kịch bản trên, khi A cập nhật số lượng X lên `7`, service phải đọc lại product X, thấy tồn kho hiện hành chỉ còn `5`, ném lỗi nghiệp vụ như `Insufficient stock`, không gọi `cartRepository.save()`, và giữ giỏ hàng không bị ghi đè bằng dữ liệu sai.

Khi A xóa sản phẩm X khỏi giỏ sau khi X đã bị xóa khỏi catalog, service phải tìm giỏ, xác nhận item đang nằm trong giỏ, bỏ item đó ra khỏi danh sách, tính lại tổng tiền và lưu giỏ. Đây là hành vi hợp lý vì thao tác remove không cần tồn kho hay giá hiện hành của product.
