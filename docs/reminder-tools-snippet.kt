        // Reminders the assistant creates by voice. The owner only speaks; the model must call
        // these tools instead of merely promising to remember. The speaker stores the alarm and
        // rings/speaks it repeatedly until the top button is pressed or self.reminder.stop runs.
        .add(tool(
            "self.reminder.create",
            "Tạo lịch nhắc/báo thức trên loa. LUÔN gọi công cụ này khi người dùng nói đặt nhắc, hẹn giờ, " +
                "báo thức, ví dụ '7 giờ 30 sáng hằng ngày nhắc uống thuốc', 'sau 10 phút nhắc uống nước', " +
                "'bảy giờ rưỡi tối nhắc chuẩn bị đồ'. Không tự nói đã đặt lịch nếu chưa gọi công cụ. " +
                "Đổi giờ nói thành 24 giờ dạng HH:mm theo giờ địa phương của loa. Nếu người dùng nói " +
                "'sau X phút/tiếng', tự tính giờ đích từ giờ hiện tại. repeat='daily' nếu hằng ngày/mỗi ngày, " +
                "'once' nếu chỉ một lần. Sau khi tạo, đọc lại ngắn gọn giờ và nội dung để người dùng xác nhận.\n" +
                "Args:\n  time: giờ nhắc HH:mm, ví dụ 07:30 hoặc 19:30.\n" +
                "  text: nội dung nhắc ngắn, ví dụ 'Uống thuốc'.\n" +
                "  repeat: 'daily' hoặc 'once'.",
            arguments(
                JSONObject()
                    .put("time", JSONObject().put("type", "string").put("description", "Giờ nhắc dạng HH:mm 24 giờ."))
                    .put("text", JSONObject().put("type", "string").put("description", "Nội dung nhắc."))
                    .put("repeat", JSONObject().put("type", "string").put("description", "daily hoặc once.")),
                "time", "text",
            ),
        ) { args -> createReminder(args) })
        .add(tool(
            "self.reminder.list",
            "Liệt kê các lịch nhắc/báo thức đang có trên loa. Dùng khi người dùng hỏi có lịch nhắc nào, " +
                "mai nhắc gì, hoặc kiểm tra lịch đã đặt.",
            noArguments(),
        ) { listReminders() })
        .add(tool(
            "self.reminder.delete",
            "Xóa lịch nhắc/báo thức trên loa theo nội dung hoặc giờ. Dùng khi người dùng nói xóa/hủy lịch nhắc. " +
                "Args: text là nội dung cần xóa (ví dụ 'uống thuốc'), time là giờ HH:mm; điền ít nhất một trong hai.",
            arguments(
                JSONObject()
                    .put("text", JSONObject().put("type", "string"))
                    .put("time", JSONObject().put("type", "string")),
            ),
        ) { args -> deleteReminder(args) })
        .add(tool(
            "self.reminder.stop",
            "Tắt tiếng nhắc/báo thức đang kêu. Dùng khi người dùng nói OK, được rồi, tắt nhắc, dừng báo thức " +
                "trong lúc loa đang nhắc lặp lại.",
            noArguments(),
        ) {
            info.dourok.voicebot.alarm.AlarmRinger.stop("người dùng nói OK")
            success("Đã tắt nhắc việc")
        })
