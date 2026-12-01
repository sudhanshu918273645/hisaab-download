---
name: hisaab-copy-hindi
description: Use when adding or changing any user-visible string in Hisaab. Hindi and English microcopy table, tone rules, and the rule that every key exists in values and values-hi.
---

# Hisaab microcopy
Source: docs/HISAAB_UI_MASTER_SKILL.md section 12.

## 12. Microcopy (Hinglish default, Hindi and English variants)

Voice: short, respectful, active, in the everyday language of the shop counter. No jargon (not "ledger", "transaction", "sync"). No exclamation marks except the first success. Errors say what happened and what to do. Buttons name the action. Use "aap" form. The same action keeps one name through its whole flow (Save karo, then the toast says "Save ho gaya").

| Key | Hindi (values-hi) | English (values) |
|---|---|---|
| `hero_receive_label` | आपको लेना है | You will receive |
| `hero_pay_label` | देना है | To pay |
| `hero_net_label` | कुल | Net |
| `btn_got` | पैसा मिला | Payment received |
| `btn_gave` | उधार दिया | Gave credit |
| `btn_got_supplier` | माल लिया | Took goods |
| `btn_gave_supplier` | पैसे दिए | Paid |
| `btn_save` | सेव करो | Save |
| `btn_continue` | आगे बढ़ो | Continue |
| `btn_start` | शुरू करो | Get started |
| `btn_remind` | रिमाइंडर भेजो | Send reminder |
| `running_balance` | बाकी %1$s | Balance %1$s |
| `settled` | हिसाब साफ़ | All settled |
| `owes_you` | लेना है | Owes you |
| `you_owe` | देना है | You owe |
| `days_pending` | %1$d दिन से बाकी | Pending %1$d days |
| `search_hint` | नाम या नंबर खोजो | Search name or number |
| `note_hint` | नोट लिखो (ज़रूरी नहीं) | Add a note (optional) |
| `undo` | वापस लाओ | Undo |
| `entry_deleted` | एंट्री हटा दी | Entry deleted |
| `saved` | सेव हो गया | Saved |
| `pin_warning` | PIN भूल गए तो डेटा वापस नहीं आएगा | If you forget the PIN, data cannot be recovered |
| `pin_wrong` | गलत PIN। %1$d मौके बचे | Wrong PIN. %1$d tries left |
| `pin_locked` | %1$d सेकंड बाद कोशिश करो | Try again in %1$d seconds |
| `empty_customers_title` | पहला कस्टमर जोड़ो | Add your first customer |
| `empty_customers_body` | नाम और नंबर डालो, बाकी हम संभालेंगे | Add a name and number, we handle the rest |
| `empty_ledger_title` | पहली एंट्री लिखो | Write the first entry |
| `empty_reminders_title` | कोई रिमाइंडर नहीं | No reminders |
| `empty_search_title` | कोई नहीं मिला | No matches |
| `voice_listening` | बोलो… | Listening… |
| `voice_confirm` | सही है, सेव करो | Looks right, save |
| `backup_last` | आखिरी बैकअप: %1$s | Last backup: %1$s |
| `backup_stale` | 7 दिन से बैकअप नहीं लिया | No backup in 7 days |
| `offline_note` | ये सिर्फ़ आपके फ़ोन में रहता है | This stays only on your phone |
| `reminder_default_hi` | नमस्ते {name} जी, आपका ₹{amount} बाकी है। कृपया सुविधा से भेज दीजिए। धन्यवाद, {shop} | (Hindi only) |
| `reminder_default_en` | (English only) | Hello {name}, a gentle reminder that ₹{amount} is pending. Kindly pay when convenient. Thank you, {shop} |

Rules for errors and emptiness: never "Oops", never apologise, always give the fix ("Mobile number 10 digit ka hona chahiye"). Reminder messages are polite, never threatening, and must be editable before sending.

---
