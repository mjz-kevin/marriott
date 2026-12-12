package com.marriott.mrt.core.network.services.trips.response.item_stay;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.Nullable;

import com.marriott.lockframework.v2.model.MobileKeyVendor;
import com.marriott.mrt.v10.core.persistence.models.trips.TripsRoomDetailsModel;

import org.apache.commons.lang3.StringUtils;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Created by jgarduno on 2/2/18.
 */

public class RoomInformation implements Parcelable {

    public static final String LOCK_VENDOR_VING_MPG = "Ving";
    public static final String LOCK_VENDOR_KABA_MPG = "Saflok";
    public static final String LOCK_VENDOR_ONITY_MPG = "Onity";

    private String lockVendor;
    private String propertyCode;
    private String roomNumber;
    private String alphaNumericRoomNumber;
    private String altRoomNumber;
    private Date keyTimeIssued;
    private List<String> mCommonAreas;

    //Adding support for v10's initial release. This class should be refactored afterwards
    public RoomInformation(TripsRoomDetailsModel tripsRoomDetailsModel) {
        lockVendor = tripsRoomDetailsModel.getLockVendor() == null ? null : tripsRoomDetailsModel.getLockVendor().getVendorName();
        roomNumber = tripsRoomDetailsModel.getRoomNumber();
        String timeIssued = tripsRoomDetailsModel.getKeyTimeIssued();
        if (timeIssued != null && !timeIssued.isEmpty()) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(Long.parseLong(timeIssued));
            keyTimeIssued = calendar.getTime();
        }
    }

    @Nullable
    public MobileKeyVendor getMobileKeyLockVendor() {
        return MobileKeyVendor.Companion.from(lockVendor);
    }

    public RoomInformation(List<RoomInformationBlock> roomInformationBlocks) {
        if (roomInformationBlocks != null) {
            for (int i = 0; i < roomInformationBlocks.size(); i++) {
                RoomInformationBlock roomBlock = roomInformationBlocks.get(i);
                if (StringUtils.equalsIgnoreCase(roomBlock.getRoomInformationCode(), RoomInformationItem.ROOM_INFORMATION_LOCK_VENDOR)) {
                    lockVendor = roomBlock.getValue();
                    continue;
                } else if (StringUtils.equalsIgnoreCase(roomBlock.getRoomInformationCode(), RoomInformationItem.ROOM_INFORMATION_ROOM_NUMBER)) {
                    roomNumber = roomBlock.getValue();
                    continue;
                } else if (StringUtils.equalsIgnoreCase(roomBlock.getRoomInformationCode(), RoomInformationItem.ROOM_INFORMATION_APLHA_NUMERIC_ROOM_NUMBER)) {
                    alphaNumericRoomNumber = roomBlock.getValue();
                    continue;
                } else if (StringUtils.equalsIgnoreCase(roomBlock.getRoomInformationCode(), RoomInformationItem.ROOM_INFORMATION_ALT_ROOM_NUM)) {
                    altRoomNumber = roomBlock.getValue();
                    continue;
                } else if (StringUtils.equalsIgnoreCase(roomBlock.getRoomInformationCode(), RoomInformationItem.ROOM_INFORMATION_KEY_TIME_ISSUED)) {
                    String timeIssued = roomBlock.getValue();
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTimeInMillis(Long.parseLong(timeIssued));
                    keyTimeIssued = calendar.getTime();
                    continue;
                }
            }
        }
    }

    protected RoomInformation(Parcel in) {
        lockVendor = in.readString();
        propertyCode = in.readString();
        roomNumber = in.readString();
        keyTimeIssued = (Date) in.readSerializable();
    }

    public static final Creator<RoomInformation> CREATOR = new Creator<RoomInformation>() {
        @Override
        public RoomInformation createFromParcel(Parcel in) {
            return new RoomInformation(in);
        }

        @Override
        public RoomInformation[] newArray(int size) {
            return new RoomInformation[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(lockVendor);
        dest.writeString(propertyCode);
        dest.writeString(roomNumber);
        dest.writeSerializable(keyTimeIssued);
    }

    public Date getKeyTimeIssued() {
        return keyTimeIssued;
    }

    public String getLockVendor() {
        return lockVendor;
    }

    public String getPropertyCode() {
        return propertyCode;
    }

    public void setPropertyCode(String property) {
        this.propertyCode = property;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getAltRoomNumber() {
        return altRoomNumber;
    }

    /**
     * Room number in the configuration file located in MPG is currently mismatched with the
     * room number in Locker server.
     * For ex: Gaylord has PMS room number C1161 but the lock vendor server configuration has 21161.
     * The mismatch exist. With the mismatch, the current MK page will display "C1161",
     * but the correct format should be "Cascade 1161"
     **/
    public String getAlphaNumericRoomNumber() {
        return alphaNumericRoomNumber;
    }

    public List<String> getCommonAreas() {
        return mCommonAreas;
    }

    public void setCommonAreas(List<String> commonAreas) {
        this.mCommonAreas = commonAreas;
    }
}
