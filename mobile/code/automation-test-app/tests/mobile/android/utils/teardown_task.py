from tests.mobile.android.utils.generate_context import Context
from tests.utils.logger import logger
from tests.mobile.android.steps.flows.cancel_reservations import cancel_a_reservation, cancel_all_reservations
from tests.mobile.android.steps.flows.credit_cards_handler import remove_all_credit_cards
from allure import step

TASK_LIST = [
    cancel_a_reservation,
    cancel_all_reservations,
    remove_all_credit_cards,
]


def get_task(task_name: str):
    for _task in TASK_LIST:
        if task_name == _task.__name__:
            return _task
    logger.error(f'teardown task: not found task {task_name}')
    return None


def case_teardown(driver, context:Context):
    task_list = context.teardown_task
    if not task_list:
        return
    with step('[Teardown] customizing teardown task'):
        for task in task_list:
            if isinstance(task, str):
                task = get_task(task)
            if not task:
                continue
            with step(str(task.__name__)):
                try:
                    logger.info(f'teardown task: {task.__name__}')
                    task(driver=driver, context=context)
                except Exception:
                    logger.error(f'teardown task fail: {task.__name__}')
