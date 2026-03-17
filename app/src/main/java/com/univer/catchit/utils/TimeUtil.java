package com.univer.catchit.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class TimeUtil {

    /**
     * @param date1
     * @param date2
     * @return
     */
    public static long differDay(String date1, String date2) {
        Date format1 = null;
        Date format2 = null;
        try {
            format1 = new SimpleDateFormat("yyyy-MM-dd").parse(date1);
            format2 = new SimpleDateFormat("yyyy-MM-dd").parse(date2);
        } catch (Exception err) {
        }

        long diffSec = (format1.getTime() - format2.getTime()) / 1000; //초 차이
        long diffDays = diffSec / (24 * 60 * 60); //일자수 차이
        return diffDays;
    }

    /**
     * @param date1
     * @param date2
     * @return
     */
    public static long differMin(String date1, String date2) {
        Date format1 = null;
        Date format2 = null;
        try {
            format1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(date1);
            format2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(date2);
        } catch (Exception err) {
        }

        long diffSec = (format1.getTime() - format2.getTime()) / 1000; //초 차이
        long diffMin = diffSec / 60; //일자수 차이
        return diffMin;
    }

    /**
     * @param date1
     * @param date2
     * @return
     */
    public static long differHour(String date1, String date2) {
        Date format1 = null;
        Date format2 = null;
        try {
            format1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(date1);
            format2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(date2);
        } catch (Exception err) {
        }

        long diffSec = (format1.getTime() - format2.getTime()) / 1000; //초 차이
        long diffMin = diffSec / 60; //일자수 차이
        long diffHour = diffMin / 60;
        return diffHour;
    }

    /**
     * @param date1
     * @param date2
     * @return
     */
    public static long differSec(String date1, String date2) {
        Date format1 = null;
        Date format2 = null;
        try {
            format1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(date1);
            format2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(date2);
        } catch (Exception err) {
        }

        long diffSec = (format1.getTime() - format2.getTime()) / 1000; //초 차이
        return diffSec;
    }


    /**
     * 캘런더를 문자열 날짜 형식으로
     *
     * @param calendar
     * @return
     */
    public static String calToDateString(Calendar calendar) {
        String year = "" + calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        String monthStr = "" + month;
        if (month < 10) {
            monthStr = "0" + month;
        }
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        String dayStr = "" + day;
        if (day < 10) {
            dayStr = "0" + day;
        }
        String date = year + "-" + monthStr + "-" + dayStr;
        return date;
    }

    public static ArrayList<String> getDifferDayList(String date1, String date2) {

        ArrayList<String> dateList = new ArrayList<String>();
        dateList.add(date1);


        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        try {
            cal.setTime(dateFormat.parse(date1));
        } catch (Exception err) {
        }

        while (!date1.equals(date2)) { //다르다면 실행, 동일 하다면 빠져나감


            cal.add(Calendar.DATE, 1); //1달 더해줌
            date1 = dateFormat.format(cal.getTime()); //비교를 위한 값 셋팅
            dateList.add(date1);
        }
        return dateList;
    }

    public static Date stringTodate(String date, String format) {

        Date parse_date = null;
        SimpleDateFormat dateFormat1 = new SimpleDateFormat(format);

        try {

            parse_date = dateFormat1.parse(date);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return parse_date;
    }

    public static String dateToString(Date date, String format) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(format);
        String dateStr = dateFormat.format(date.getTime());
        return dateStr;
    }


    public static String timeConvert(String date, String format1, String format2) {
        String dateStr = "";
        try {
            Date dateD = TimeUtil.stringTodate(date, format1);
            dateStr = TimeUtil.dateToString(dateD, format2);
        } catch (Exception err) {
        }
        ;

        return dateStr;
    }

    public static String calToDateString(Calendar calendar, String format) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(format);
        Date nowDate = calendar.getTime();
        String toDay = dateFormat.format(nowDate);
        return toDay;
    }

    public static String getDayOfWeekString(int dayOfWeek) {
        switch (dayOfWeek) {
            case Calendar.SUNDAY:
                return "일";
            case Calendar.MONDAY:
                return "월";
            case Calendar.TUESDAY:
                return "화";
            case Calendar.WEDNESDAY:
                return "수";
            case Calendar.THURSDAY:
                return "목";
            case Calendar.FRIDAY:
                return "금";
            case Calendar.SATURDAY:
                return "토";
            default:
                return "";
        }
    }

    // 문자열을 Calendar 객체로 변환하는 함수
    public static Calendar stringToCalendar(String dateString, String dateFormat) {
        SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);

        try {
            Date date = sdf.parse(dateString);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            return calendar;
        } catch (ParseException e) {
            e.printStackTrace();
            return null; // 변환 실패 시 null 반환
        }
    }


    //yyyyMMdd
    public static boolean isUnder14(String birthDateString, String format) throws ParseException {
        // 생년월일 문자열을 Date 객체로 변환합니다.
        SimpleDateFormat dateFormat = new SimpleDateFormat(format);
        Date birthDate = dateFormat.parse(birthDateString);

        // 현재 날짜를 가져옵니다.
        Calendar today = Calendar.getInstance();

        // 생년월일을 Calendar 객체로 변환합니다.
        Calendar birthDay = Calendar.getInstance();
        birthDay.setTime(birthDate);

        // 생년월일로부터 현재까지의 연수를 계산합니다.
        int age = today.get(Calendar.YEAR) - birthDay.get(Calendar.YEAR);

        // 생일이 지나지 않았으면 연수를 1년 줄입니다.
        if (today.get(Calendar.DAY_OF_YEAR) < birthDay.get(Calendar.DAY_OF_YEAR)) {
            age--;
        }

        // 14세 미만인지 확인합니다.
        return age < 14;
    }

    // 특정 날짜가 두 날짜 사이에 포함되는지 확인하는 함수
    public static boolean isDateBetween(String currentDateStr, String startDateStr, String endDateStr) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date currentDate = dateFormat.parse(currentDateStr); // 현재 날짜
            Date startDate = dateFormat.parse(startDateStr);     // 시작 날짜
            Date endDate = dateFormat.parse(endDateStr);         // 종료 날짜

            // 두 날짜 사이 또는 경계에 있는지 확인
            return (currentDate.equals(startDate) || currentDate.equals(endDate) ||
                    (currentDate.after(startDate) && currentDate.before(endDate)));
        } catch (Exception e) {
            return false;
        }
    }


    /**
     * 현재 시간이 시작 시간과 종료 시간 사이에 있는지 확인합니다.
     * 조건: start_time <= 현재 시간 < end_time
     * * @param startTime "00:00" 형식의 문자열
     * @param endTime   "11:59" 형식의 문자열
     * @return 리워드 수령 가능 여부
     */
    public static boolean isRewardAvailable(String startTime, String endTime) {
        try {
            // 1. "HH:mm" 형식의 포맷터 정의
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

            // 2. 문자열을 LocalTime 객체로 변환
            LocalTime start = LocalTime.parse(startTime, formatter);
            LocalTime end = LocalTime.parse(endTime, formatter);

            // 3. 현재 시스템 시각 가져오기
            LocalTime now = LocalTime.now();

            // 4. 조건 체크: (현재가 시작과 같거나 이후) AND (현재가 종료 이전)
            // isBefore, isAfter, equals 메서드를 조합합니다.
            return (!now.isBefore(start)) && now.isBefore(end);

        } catch (Exception e) {
            e.printStackTrace();
            return false; // 데이터 형식이 잘못된 경우 안전하게 false 반환
        }
    }

}

