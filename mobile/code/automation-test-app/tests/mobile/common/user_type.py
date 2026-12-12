from enum import Enum
import re


class UserType(str, Enum):
    guest = "Guest"
    member_user = "MemberUser"
    silver_user = "SilverUser"
    gold_user = "GoldUser"
    platinum_user = "PlatinumUser"
    titanium_user = "TitaniumUser"
    ambassador_user = "AmbassadorUser"
    point_user = "PointUser"
    nua_user = "NuaUser"
    fna_user = "FnaUser"
    profile_user = "ProfileUser"
    non_cn_user = "NonCnUser"

    @classmethod
    def contains(cls, member):
        return member in cls.__members__.values()

    @classmethod
    def values(cls):
        return [i.value for i in cls.__members__.values()]

    @classmethod
    def keys(cls):
        return [i for i in cls.__members__.keys()]

    @classmethod
    def dict(cls):
        return {k: v.value for k, v in cls.__members__.items()}

    @classmethod
    def get(cls, value: str):
        for k, v in cls.__members__.items():
            if v.value == value:
                return getattr(cls, k)
        return None

    @property
    def key(self):
        return self._name_

    @property
    def env_acc_no(self):
        _str = re.sub(r'(?<=[a-z0-9])(?=[A-Z])', '_', self.value)
        return f'{_str}_ACC_NO'.upper()

    @property
    def env_pwd(self):
        _str = re.sub(r'(?<=[a-z0-9])(?=[A-Z])', '_', self.value)
        return f'{_str}_PWD'.upper()


if __name__ == '__main__':
    print(UserType.keys())
    print(UserType.values())
    print(UserType.dict())
    print(UserType.contains('ambassador_user'))
    print(type(UserType.get('PlatinumUser')))
    a = UserType.get('PlatinumUser')
    print(a.env_acc_no)
