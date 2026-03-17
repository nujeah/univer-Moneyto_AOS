package com.univer.catchit.database;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "cc_marker",
        indices = {
                @Index(
                        value = {"latitude", "longitude", "use_yn", "state", "marker_type"},
                        name = "idx_marker_search_optimized"
                )
        }
)
public class MarkerEntity {
    @PrimaryKey
    @NonNull // PrimaryKey는 Null이 될 수 없습니다.
    @ColumnInfo(name = "marker_id")
    public String markerId; // 서버에서 오는 String ID 그대로 사용

    public String name;
    public String latitude;
    public String longitude;
    public String address;

    @ColumnInfo(name = "address_detail")
    public String addressDetail;

    @ColumnInfo(name = "post_code")
    public String postCode;

    @ColumnInfo(name = "marker_type")
    public String markerType;

    @ColumnInfo(name = "christmasbell_yn")
    public String christmasbellYn;

    public String state;

    @ColumnInfo(name = "register_type")
    public String registerType;

    public String point;

    @ColumnInfo(name = "start_date")
    public String startDate;

    @ColumnInfo(name = "end_date")
    public String endDate;

    @ColumnInfo(name = "max_person")
    public String maxPerson;

    @ColumnInfo(name = "max_pet")
    public String maxPet;

    @ColumnInfo(name = "person_point")
    public String personPoint;

    @ColumnInfo(name = "pet_point")
    public String petPoint;

    public String business;

    @ColumnInfo(name = "store_url")
    public String storeUrl;

    @ColumnInfo(name = "offerwall_url")
    public String offerwallUrl;

    @ColumnInfo(name = "store_logo_image_id")
    public String storeLogoImageId;

    @ColumnInfo(name = "store_main_image_ids")
    public String storeMainImageIds;

    @ColumnInfo(name = "store_information_image_id")
    public String storeInformationImageId;

    @ColumnInfo(name = "store_information")
    public String storeInformation;

    @ColumnInfo(name = "store_time_info")
    public String storeTimeInfo;

    @ColumnInfo(name = "store_holiday_info")
    public String storeHolidayInfo;

    public String firstimage;
    public String memo;

    @ColumnInfo(name = "reg_date")
    public String regDate;

    @ColumnInfo(name = "upt_date")
    public String uptDate;

    @ColumnInfo(name = "use_yn")
    public String useYn;

    public String firstimage2;
    public String contentid;

    @ColumnInfo(name = "migration_yn")
    public String migrationYn;
}