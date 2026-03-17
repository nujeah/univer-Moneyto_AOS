package com.univer.catchit.utils;


import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.widget.TextView;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class TextUtil {

    /**
     * 문자 복사
     *
     * @param context
     * @param copyStr TODO: 향후 더 디테일하게 작성해보기
     */
    public static void textToClipboardCopy(Context context, String copyStr) {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.HONEYCOMB) {
            android.text.ClipboardManager clipboard = (android.text.ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setText(copyStr);
        } else {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("MoneyTo", copyStr);
            clipboard.setPrimaryClip(clip);
        }
    }
    public static void textviewUnderLine(TextView textView, String text){
        UnderlineSpan underlineSpan = new UnderlineSpan();
        String message = textView.getText().toString();
        SpannableString content = new SpannableString(message);


        int targetStartIndex = message.indexOf(text);
        int targetEndIndex = targetStartIndex + (text).length();

        content.setSpan(underlineSpan, targetStartIndex, targetEndIndex, Spanned.SPAN_MARK_MARK);
        textView.setText(content);
    }

    /**
     * this function check source whether source is null and empty or not.
     *
     * @param source
     * @return
     */
    public static boolean isNull(String source) {
        boolean isNull = false;
        if (source == null || TextUtils.isEmpty(source))
            isNull = true;
        return isNull;
    }


    public static boolean isValidPassword(String password, int length) {

        Pattern pattern;
        Matcher matcher;
        final String PASSWORD_PATTERN = "^(?=.*[a-zA-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+{}|[\\\\]\\\\:\";',./?><~`]).{8,15}$";

        pattern = Pattern.compile(PASSWORD_PATTERN);
        matcher = pattern.matcher(password);

        return matcher.matches();

    }

    /**
     * 이메일 형식 체크(해당 정규화에 정확히 맞는지)
     *
     * @return
     */
    public static boolean isEmailCheck(String email) {
        boolean isConfirm = false;
        if (email != null && !email.isEmpty()) {
            String rule = "^[_A-Za-z0-9-]+(\\.[_A-Za-z0-9-]+)*@[_A-Za-z0-9-]+(\\.[_A-Za-z0-9-]+)*(\\.[A-Za-z]{1,})$";
            isConfirm = Pattern.matches(rule, email);
        }
        return isConfirm;
    }

    public static String makeStringWithComma(String string, boolean ignoreZero) {
        if (string == null || string.length() == 0) {
            return "";
        }
        try {
            if (string.indexOf(".") >= 0) {
                double value = Double.parseDouble(string);
                if (ignoreZero && value == 0) {
                    return "";
                }
                DecimalFormat format = new DecimalFormat("###,##0.00");
                return format.format(value);
            } else {
                long value = Long.parseLong(string);
                if (ignoreZero && value == 0) {
                    return "";
                }
                DecimalFormat format = new DecimalFormat("###,###");
                return format.format(value);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return string;
    }
    public static void setTextViewColorPartial(TextView view, String fulltext, String subtext, String color, Typeface typeface, boolean isUnderLine) {
        view.setText(fulltext, TextView.BufferType.SPANNABLE);
        Spannable str = (Spannable) view.getText();
        int i = fulltext.indexOf(subtext);
        if (i < 0) return;
        if (!TextUtil.isNull(color)) {
            str.setSpan(new ForegroundColorSpan(Color.parseColor(color)), i, i + subtext.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if(isUnderLine){
            str.setSpan(new UnderlineSpan(), i, i + subtext.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        if (typeface != null) {
            str.setSpan(new CustomTypefaceSpan("", typeface), i, i + subtext.length(), Spannable.SPAN_EXCLUSIVE_INCLUSIVE);
        }
    }


    public static void setTextViewColorPartial(TextView view, String fulltext, int start,int end , String color, Typeface typeface, boolean isUnderLine) {
        view.setText(fulltext, TextView.BufferType.SPANNABLE);
        Spannable str = (Spannable) view.getText();
        if (!TextUtil.isNull(color)) {
            str.setSpan(new ForegroundColorSpan(Color.parseColor(color)), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if(isUnderLine){
            str.setSpan(new UnderlineSpan(), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        if (typeface != null) {
            str.setSpan(new CustomTypefaceSpan("", typeface), start, end, Spannable.SPAN_EXCLUSIVE_INCLUSIVE);
        }
    }


    public static void setTextViewColorPartial(TextView view, String fulltext, ArrayList<String> subtexts, String color, Typeface typeface, boolean isUnderLine) {
        view.setText(fulltext, TextView.BufferType.SPANNABLE);
        Spannable str = (Spannable) view.getText();

        int lastIndx = 0;
        for(String subtext : subtexts){
            int i = fulltext.indexOf(subtext,lastIndx);
            if (i < 0) return;
            lastIndx = i + subtext.length();
            if (!TextUtil.isNull(color)) {
                str.setSpan(new ForegroundColorSpan(Color.parseColor(color)), i, i + subtext.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            if (typeface != null) {
                str.setSpan(new CustomTypefaceSpan("", typeface), i, i + subtext.length(), Spannable.SPAN_EXCLUSIVE_INCLUSIVE);
            }
            if(isUnderLine){
                str.setSpan(new UnderlineSpan(), i, i + subtext.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
    }

    public static boolean isValidCellPhoneNumber(String cellphoneNumber) {

        boolean returnValue = false;
        try {
            String regex = "^\\s*(010|011|016|017|018|019)(-|\\)|\\s)*(\\d{3,4})(-|\\s)*(\\d{4})\\s*$";

            Pattern p = Pattern.compile(regex);
            Matcher m = p.matcher(cellphoneNumber);
            if (m.matches()) {
                returnValue = true;
            }

            if (returnValue && cellphoneNumber != null
                    && cellphoneNumber.length() > 0
                    && cellphoneNumber.startsWith("010")) {
                cellphoneNumber = cellphoneNumber.replace("-", "");
                if (cellphoneNumber.length() != 11) {
                    returnValue = false;
                }
            }
            return returnValue;
        } catch (Exception e) {
            return false;
        }

    }

    public static int getStringToInt(String intStr, int defaultInt){
        try {
            return Integer.parseInt(intStr);
        }catch (Exception err){
            return defaultInt;
        }
    }
    public static double getStringToDouble(String intStr, double defaultDouble){
        try {
            return Double.parseDouble(intStr);
        }catch (Exception err){
            return defaultDouble;
        }
    }


    public static String formatPhoneNumber(String phoneNumber) {
        if(TextUtil.isNull(phoneNumber)) return phoneNumber;
        // 숫자만 남기기 위해 모든 숫자가 아닌 문자를 제거
        phoneNumber = phoneNumber.replaceAll("[^0-9]", "");

        // 휴대폰 번호 길이에 따라 포맷팅
        if (phoneNumber.length() == 10) {
            // 10자리 번호 (예: 01012345678)
            return phoneNumber.replaceFirst("(\\d{3})(\\d{3})(\\d{4})", "$1-$2-$3");
        } else if (phoneNumber.length() == 11) {
            // 11자리 번호 (예: 01012345678)
            return phoneNumber.replaceFirst("(\\d{3})(\\d{4})(\\d{4})", "$1-$2-$3");
        } else {
            // 올바르지 않은 번호 길이
            return phoneNumber;
        }
    }

    // 생년월일 유효성 검사 함수
    public static boolean isValidBirthDate(String birthDate) {
        // 날짜 형식 지정 (yyyy-MM-dd 형식)
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        dateFormat.setLenient(false); // 날짜 유효성 엄격하게 체크

        try {
            // 문자열을 날짜로 파싱
            Date date = dateFormat.parse(birthDate);
            return true; // 파싱에 성공하면 유효한 날짜
        } catch (ParseException e) {
            return false; // 파싱 실패 시 유효하지 않음 (잘못된 형식)
        }
    }

    public static String formatDecimal(double value) {
        if (value % 1 == 0) {
            // 정수면 정수형으로 변환해서 출력
            return String.format("%d", (long) value);
        } else {
            // 소수점 이하가 있으면 그대로 출력
            return String.valueOf(value);
        }
    }
}