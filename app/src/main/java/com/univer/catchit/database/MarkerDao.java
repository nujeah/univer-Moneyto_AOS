package com.univer.catchit.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Dao
public abstract class MarkerDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public abstract void insertMarkers(List<MarkerEntity> markers);

    @Query("SELECT * FROM cc_marker WHERE " +
            "CAST(latitude AS REAL) BETWEEN :minLat AND :maxLat " +
            "AND CAST(longitude AS REAL) BETWEEN :minLon AND :maxLon " +
            "AND use_yn = 'y' " +
            "AND state = 'active' " +
            "AND (" +
            "    marker_type = 'basic' " +
            "    OR (marker_type = 'ad' AND :today BETWEEN date(start_date) AND date(end_date))" +
            ") " +
            // 피타고라스 정리를 이용한 거리 근사치 정렬 (좌표값의 차이 제곱의 합)
            "ORDER BY ( (CAST(latitude AS REAL) - :centerLat) * (CAST(latitude AS REAL) - :centerLat) + " +
            "(CAST(longitude AS REAL) - :centerLon) * (CAST(longitude AS REAL) - :centerLon) ) ASC " +
            "LIMIT 200")
    public abstract List<MarkerEntity> getMarkersInBoundary(
            double minLat, double maxLat, double minLon, double maxLon,
            double centerLat, double centerLon, String today);

    @Query("SELECT * FROM cc_marker")
    public abstract List<MarkerEntity> getAllMarkers();

    @Query("SELECT COUNT(*) FROM cc_marker")
    public abstract int getMarkerCount();

    /**
     * 백그라운드 전체 동기화용 트랜잭션 메서드
     * 신규는 Insert, 기존 데이터는 6개 핵심 필드 비교 후 변경 시에만 Update
     */
    @Transaction
    public void updateChangedMarkers(List<MarkerEntity> serverMarkers) {
        // 1. 현재 로컬 DB의 데이터를 모두 가져와 Map으로 구성 (조회 성능 최적화)
        List<MarkerEntity> localMarkers = getAllMarkers();
        HashMap<String, MarkerEntity> localMap = new HashMap<>();
        for (MarkerEntity m : localMarkers) {
            localMap.put(m.markerId, m);
        }

        List<MarkerEntity> toUpdateList = new ArrayList<>();

        for (MarkerEntity s : serverMarkers) {
            MarkerEntity l = localMap.get(s.markerId);

            if (l == null) {
                // 신규 마커인 경우 리스트에 추가
                toUpdateList.add(s);
            } else {
                // 기존 마커인 경우: name, latitude, longitude, address, state, point 필드 비교
                boolean isChanged = !isEqual(l.name, s.name) ||
                        !isEqual(l.latitude, s.latitude) ||
                        !isEqual(l.longitude, s.longitude) ||
                        !isEqual(l.address, s.address) ||
                        !isEqual(l.state, s.state) ||
                        !isEqual(l.point, s.point);

                if (isChanged) {
                    // 변경사항이 있을 때만 업데이트 리스트에 추가
                    toUpdateList.add(s);
                }
            }
        }

        // 2. 변경되거나 새로 추가된 데이터만 한 번에 저장
        if (!toUpdateList.isEmpty()) {
            insertMarkers(toUpdateList);
        }
    }

    // Null-Safe 문자열 비교 함수
    private boolean isEqual(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }
}