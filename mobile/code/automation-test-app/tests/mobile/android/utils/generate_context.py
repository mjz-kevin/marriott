from datetime import datetime, date
from pydantic import BaseModel
from typing import Optional, List, Literal, Dict

from tests.mobile.common.user_type import UserType


class AppInfo(BaseModel):
    app_name: str = '万豪旅享家 Stg'
    app_package: str = 'com.marriott.mrt_stg_cn'


class UserInfo(BaseModel):
    user_type: Optional[UserType] = None
    user_id: Optional[str] = None
    user_pwd: Optional[str] = None


class WishData(BaseModel):
    folder_name: Optional[str] = None
    property_name: Optional[str] = None


class UserData(BaseModel):
    wish_list: List[WishData] = []
    fna_count: Optional[int] = None


class Reservation(BaseModel):
    confirm_number: Optional[str] = None
    property_name: Optional[str] = None
    cost_mode: Literal[None, 'cash', 'point', 'cash+point'] = None
    cost_total: Optional[float] = None
    cost_total_point: Optional[float] = None
    room_name: Optional[str] = None
    rate_name: Optional[str] = None
    preference: List[str] = []


class Search(BaseModel):
    location: Optional[str] = None
    start_date: Optional[date] = None
    end_date: Optional[date] = None
    use_point: bool = False
    special_code: Optional[str] = None


class Context(BaseModel):
    """
    use in Function context
    """
    teardown_task: List = []
    mock_api: bool = False
    need_record: bool = False
    app_info: AppInfo = AppInfo()
    user_info: UserInfo = UserInfo()
    search: Search = Search()
    reservation: Reservation = Reservation()
    user_data: UserData = UserData()
