// Every piece of UI text, with one column per I18n.Language (same order: ZH, EN).
// Using an enum instead of string keys means a typo is a compile error, not a blank label.
enum Text
{
    APP_TITLE("停車場管理系統", "Parking Lot Management System"),
    LANG_TOGGLE("English", "中文"),
    MENU_FILE("檔案", "File"),
    MENU_SAVE("儲存停車場…", "Save Lot…"),
    MENU_LOAD("載入停車場…", "Load Lot…"),
    MENU_DEMO("展示", "Demo"),
    MENU_SEED("加入示範車輛", "Add Demo Vehicles"),
    TAB_ENTRY("  入場  ", "  Entry  "),
    TAB_EXIT("  出場繳費  ", "  Exit & Pay  "),
    LOG_TITLE("操作紀錄", "Activity Log"),
    SUMMARY("小型空位 %d / %d　　一般空位 %d / %d　　在場車輛 %d",
            "Compact free %d / %d     Regular free %d / %d     Parked %d"),

    FLOOR_TITLE("%dF　　小型空位 %d　·　一般空位 %d", "Floor %d     Compact free %d  ·  Regular free %d"),
    SPOT_FREE("空位", "Free"),
    SPOT_COMPACT_SHORT("小型", "Compact"),
    SPOT_REGULAR_SHORT("一般", "Regular"),
    SPOT_COMPACT("小型車位", "compact spot"),
    SPOT_REGULAR("一般車位", "regular spot"),
    TIP_OCCUPIED("%s，點一下前往出場繳費", "%s — click to check out"),
    TIP_FREE("%s，空位", "%s, free"),

    VEHICLE_CAR("汽車", "Car"),
    VEHICLE_MOTORCYCLE("機車", "Motorcycle"),
    VEHICLE_WITH_RATE("%s（每小時 $%d）", "%s ($%d per hour)"),

    ENTRY_PLATE("車牌號碼", "License plate"),
    ENTRY_KIND("車種", "Vehicle type"),
    ENTRY_TIME("模擬入場時間（展示用）", "Simulated entry time (demo)"),
    ENTRY_TIME_TIP("讓車輛假裝較早入場，上台展示時能立刻看到停車費",
                   "Pretend the vehicle arrived earlier so a fee shows up right away"),
    ENTRY_NOW("現在", "Now"),
    ENTRY_HOURS_AGO("%d 小時前", "%d h ago"),
    ENTRY_BUTTON("入場並發票", "Park & Issue Ticket"),
    ENTRY_SUCCESS("入場成功", "Vehicle parked"),
    LBL_TICKET("票號：", "Ticket: "),
    LBL_PLATE("車牌：", "Plate: "),
    LBL_SPOT("車位：", "Spot: "),
    LBL_ENTRY("入場：", "Entered: "),

    EXIT_TICKET("票號（可選擇或自行輸入）", "Ticket ID (pick or type)"),
    EXIT_QUOTE("查詢費用", "Get Fee"),
    EXIT_DURATION("已停：%d 小時 %d 分（未滿 1 小時以 1 小時計）", "Parked: %d h %d min (partial hours round up)"),
    EXIT_DUE("應繳 $%d", "Amount due $%d"),
    EXIT_METHOD("付款方式", "Payment method"),
    EXIT_PAY("繳費出場", "Pay & Exit"),
    EXIT_DONE_TITLE("出場成功", "Checked out"),
    EXIT_DONE_BODY("票號 %s 繳費完成\n實收 $%d（%s）", "Ticket %s paid\nReceived $%d (%s)"),

    PAY_CASH("現金", "Cash"),
    PAY_CASH_AMOUNT("收取現金（元）", "Cash received ($)"),
    PAY_CHANGE("找零 $%d", "Change $%d"),
    PAY_CARD("信用卡", "Credit card"),
    PAY_CARD_NUMBER("卡號（至少 12 碼）", "Card number (12+ digits)"),
    PAY_CARD_HOLDER("持卡人", "Cardholder"),

    ERR_CODE("錯誤代碼 %d", "Error code %d"),
    ERR_FULL_TITLE("車位已滿", "Parking full"),
    ERR_FULL("目前沒有適合這台車的空位。", "No suitable spot is available for this vehicle."),
    ERR_DUP_TITLE("車輛已在場內", "Vehicle already parked"),
    ERR_DUP("這個車牌已經停在場內，不能重複入場。", "This license plate is already in the lot."),
    ERR_TICKET_TITLE("票號無效", "Invalid ticket"),
    ERR_TICKET("找不到這張票，或這張票已經繳過費。", "This ticket doesn't exist or has already been paid."),
    ERR_PAY_TITLE("付款失敗", "Payment failed"),
    ERR_PAY("付款未通過（現金不足或卡號無效），車輛仍在場內。",
            "Payment was declined (not enough cash or invalid card). The vehicle is still parked."),
    ERR_INPUT_TITLE("輸入有誤", "Invalid input"),
    ERR_NUMBER("請輸入數字金額。", "Please enter a numeric amount."),
    ERR_INPUT("請檢查輸入的資料是否完整。", "Please check that every field is filled in correctly."),
    ERR_FILE_TITLE("檔案讀寫失敗", "File error"),
    ERR_FILE("無法存取這個檔案，或檔案不是停車場存檔。", "The file can't be read or isn't a parking lot save file."),
    ERR_OTHER_TITLE("發生錯誤", "Error"),
    ERR_OTHER("發生未預期的錯誤。", "An unexpected error occurred."),

    // %1$ / %2$ / %3$ let each language put the values in its own order.
    LOG_ENTRY("入場  %1$s（%2$s）→ %3$s，票號 %4$s", "Entry  %1$s (%2$s) → %3$s, ticket %4$s"),
    LOG_EXIT("出場  %1$s，%3$s 繳費 $%2$d", "Exit  %1$s, paid $%2$d via %3$s"),
    LOG_SAVED("已儲存至 %s", "Saved to %s"),
    LOG_LOADED("已從 %s 載入（%d 輛車在場內）", "Loaded from %s (%d vehicles parked)");

    private final String[] variants;

    Text(String... variants)
    {
        this.variants = variants;
    }

    String get(Object... args)
    {
        String pattern = variants[I18n.current().ordinal()];
        return args.length == 0 ? pattern : String.format(pattern, args);
    }

    // Lets a Text be passed as a %s argument and still render in the current language.
    @Override
    public String toString()
    {
        return get();
    }
}
