import * as migration_20260428_092529_add_data_models from './20260428_092529_add_data_models'
import * as migration_20260512_054609_audiences_replace_segmentation from './20260512_054609_audiences_replace_segmentation'
import * as migration_20260512_124140_audience_parameters_time_source from './20260512_124140_audience_parameters_time_source'
import * as migration_20260514_083323_add_users_sso_fields from './20260514_083323_add_users_sso_fields'
import * as migration_20260517_121439_rbac_and_publication_workflow from './20260517_121439_rbac_and_publication_workflow'
import * as migration_20260517_121440_seed_rbac_defaults from './20260517_121440_seed_rbac_defaults'
import * as migration_20260518_054510_add_legal_pages from './20260518_054510_add_legal_pages'
import * as migration_20260518_054511_seed_legal_pages_rbac from './20260518_054511_seed_legal_pages_rbac'
import * as migration_20260518_131200_seed_viewer_role_rbac from './20260518_131200_seed_viewer_role_rbac'
import * as migration_20260520_134833_add_api_keys from './20260520_134833_add_api_keys'
import * as migration_20260520_134834_seed_api_keys_rbac from './20260520_134834_seed_api_keys_rbac'
import * as migration_20260521_144121_review_workflow_persist_status from './20260521_144121_review_workflow_persist_status'
import * as migration_20260522_134100_restrict_audience_params_editor from './20260522_134100_restrict_audience_params_editor'
import * as migration_20260525_052723_modify_camp_template from './20260525_052723_modify_camp_template'
import * as migration_20260525_060000_seed_camp_templates_rbac from './20260525_060000_seed_camp_templates_rbac'
import * as migration_20260526_085709_fix_drift from './20260526_085709_fix_drift'
import * as migration_20260528_121454_rewrite_promo_block_paths from './20260528_121454_rewrite_promo_block_paths'
import * as migration_20260529_031225_rename_hyphenated_enum_values from './20260529_031225_rename_hyphenated_enum_values'
import * as migration_20260601_055401_batch_schema_updates from './20260601_055401_batch_schema_updates'
import * as migration_20260602_054915_add_completed_review_status from './20260602_054915_add_completed_review_status'
import * as migration_20260602_071139_seed_audience_parameters from './20260602_071139_seed_audience_parameters'
import * as migration_20260602_074152_require_eid_and_roles_on_users from './20260602_074152_require_eid_and_roles_on_users'
import * as migration_20260603_043253_add_initialized_review_status from './20260603_043253_add_initialized_review_status'
import * as migration_20260605_055332_add_admin_announcement from './20260605_055332_add_admin_announcement'
import * as migration_20260611_071659_add_login_logout_to_audit_user_action from './20260611_071659_add_login_logout_to_audit_user_action'
import * as migration_20260616_084526_add_user_eid_to_audit_logs from './20260616_084526_add_user_eid_to_audit_logs'
import * as migration_20260617_072632_add_campaign_tracking_fields from './20260617_072632_add_campaign_tracking_fields'
import * as migration_20260625_013912_add_publish_metadata_fields from './20260625_013912_add_publish_metadata_fields'
import * as migration_20260626_020000_reconcile_default_audience_parameters from './20260626_020000_reconcile_default_audience_parameters'
import * as migration_20260629_025432_add_media_image_sizes from './20260629_025432_add_media_image_sizes'
import * as migration_20260701_060646_add_admin_announcement_header_footer_fields from './20260701_060646_add_admin_announcement_header_footer_fields'
import * as migration_20260701_074608_add_promo_tab_tracking from './20260701_074608_add_promo_tab_tracking'
import * as migration_20260705_082504_add_promo_tab_target from './20260705_082504_add_promo_tab_target'
import * as migration_20260707_062250_add_json_pages from './20260707_062250_add_json_pages'
import * as migration_20260707_062251_seed_json_pages_rbac from './20260707_062251_seed_json_pages_rbac'
import * as migration_20260709_085614_add_delete_user_action_option from './20260709_085614_add_delete_user_action_option'
import * as migration_20260727_083400_extend_viewer_role_read_permissions from './20260727_083400_extend_viewer_role_read_permissions'
import * as migration_20260921_024405_add_payload_3_90_auth_fields from './20260921_024405_add_payload_3_90_auth_fields'
import * as migration_20260929_104359_add_audio_player_list_to_promo_content from './20260929_104359_add_audio_player_list_to_promo_content'

export const migrations = [
  {
    up: migration_20260428_092529_add_data_models.up,
    down: migration_20260428_092529_add_data_models.down,
    name: '20260428_092529_add_data_models',
  },
  {
    up: migration_20260512_054609_audiences_replace_segmentation.up,
    down: migration_20260512_054609_audiences_replace_segmentation.down,
    name: '20260512_054609_audiences_replace_segmentation',
  },
  {
    up: migration_20260512_124140_audience_parameters_time_source.up,
    down: migration_20260512_124140_audience_parameters_time_source.down,
    name: '20260512_124140_audience_parameters_time_source',
  },
  {
    up: migration_20260514_083323_add_users_sso_fields.up,
    down: migration_20260514_083323_add_users_sso_fields.down,
    name: '20260514_083323_add_users_sso_fields',
  },
  {
    up: migration_20260517_121439_rbac_and_publication_workflow.up,
    down: migration_20260517_121439_rbac_and_publication_workflow.down,
    name: '20260517_121439_rbac_and_publication_workflow',
  },
  {
    up: migration_20260517_121440_seed_rbac_defaults.up,
    down: migration_20260517_121440_seed_rbac_defaults.down,
    name: '20260517_121440_seed_rbac_defaults',
  },
  {
    up: migration_20260518_054510_add_legal_pages.up,
    down: migration_20260518_054510_add_legal_pages.down,
    name: '20260518_054510_add_legal_pages',
  },
  {
    up: migration_20260518_054511_seed_legal_pages_rbac.up,
    down: migration_20260518_054511_seed_legal_pages_rbac.down,
    name: '20260518_054511_seed_legal_pages_rbac',
  },
  {
    up: migration_20260518_131200_seed_viewer_role_rbac.up,
    down: migration_20260518_131200_seed_viewer_role_rbac.down,
    name: '20260518_131200_seed_viewer_role_rbac',
  },
  {
    up: migration_20260520_134833_add_api_keys.up,
    down: migration_20260520_134833_add_api_keys.down,
    name: '20260520_134833_add_api_keys',
  },
  {
    up: migration_20260520_134834_seed_api_keys_rbac.up,
    down: migration_20260520_134834_seed_api_keys_rbac.down,
    name: '20260520_134834_seed_api_keys_rbac',
  },
  {
    up: migration_20260521_144121_review_workflow_persist_status.up,
    down: migration_20260521_144121_review_workflow_persist_status.down,
    name: '20260521_144121_review_workflow_persist_status',
  },
  {
    up: migration_20260522_134100_restrict_audience_params_editor.up,
    down: migration_20260522_134100_restrict_audience_params_editor.down,
    name: '20260522_134100_restrict_audience_params_editor',
  },
  {
    up: migration_20260525_052723_modify_camp_template.up,
    down: migration_20260525_052723_modify_camp_template.down,
    name: '20260525_052723_modify_camp_template',
  },
  {
    up: migration_20260525_060000_seed_camp_templates_rbac.up,
    down: migration_20260525_060000_seed_camp_templates_rbac.down,
    name: '20260525_060000_seed_camp_templates_rbac',
  },
  {
    up: migration_20260526_085709_fix_drift.up,
    down: migration_20260526_085709_fix_drift.down,
    name: '20260526_085709_fix_drift',
  },
  {
    up: migration_20260528_121454_rewrite_promo_block_paths.up,
    down: migration_20260528_121454_rewrite_promo_block_paths.down,
    name: '20260528_121454_rewrite_promo_block_paths',
  },
  {
    up: migration_20260529_031225_rename_hyphenated_enum_values.up,
    down: migration_20260529_031225_rename_hyphenated_enum_values.down,
    name: '20260529_031225_rename_hyphenated_enum_values',
  },
  {
    up: migration_20260601_055401_batch_schema_updates.up,
    down: migration_20260601_055401_batch_schema_updates.down,
    name: '20260601_055401_batch_schema_updates',
  },
  {
    up: migration_20260602_054915_add_completed_review_status.up,
    down: migration_20260602_054915_add_completed_review_status.down,
    name: '20260602_054915_add_completed_review_status',
  },
  {
    up: migration_20260602_071139_seed_audience_parameters.up,
    down: migration_20260602_071139_seed_audience_parameters.down,
    name: '20260602_071139_seed_audience_parameters',
  },
  {
    up: migration_20260602_074152_require_eid_and_roles_on_users.up,
    down: migration_20260602_074152_require_eid_and_roles_on_users.down,
    name: '20260602_074152_require_eid_and_roles_on_users',
  },
  {
    up: migration_20260603_043253_add_initialized_review_status.up,
    down: migration_20260603_043253_add_initialized_review_status.down,
    name: '20260603_043253_add_initialized_review_status',
  },
  {
    up: migration_20260605_055332_add_admin_announcement.up,
    down: migration_20260605_055332_add_admin_announcement.down,
    name: '20260605_055332_add_admin_announcement',
  },
  {
    up: migration_20260611_071659_add_login_logout_to_audit_user_action.up,
    down: migration_20260611_071659_add_login_logout_to_audit_user_action.down,
    name: '20260611_071659_add_login_logout_to_audit_user_action',
  },
  {
    up: migration_20260616_084526_add_user_eid_to_audit_logs.up,
    down: migration_20260616_084526_add_user_eid_to_audit_logs.down,
    name: '20260616_084526_add_user_eid_to_audit_logs',
  },
  {
    up: migration_20260617_072632_add_campaign_tracking_fields.up,
    down: migration_20260617_072632_add_campaign_tracking_fields.down,
    name: '20260617_072632_add_campaign_tracking_fields',
  },
  {
    up: migration_20260625_013912_add_publish_metadata_fields.up,
    down: migration_20260625_013912_add_publish_metadata_fields.down,
    name: '20260625_013912_add_publish_metadata_fields',
  },
  {
    up: migration_20260626_020000_reconcile_default_audience_parameters.up,
    down: migration_20260626_020000_reconcile_default_audience_parameters.down,
    name: '20260626_020000_reconcile_default_audience_parameters',
  },
  {
    up: migration_20260629_025432_add_media_image_sizes.up,
    down: migration_20260629_025432_add_media_image_sizes.down,
    name: '20260629_025432_add_media_image_sizes',
  },
  {
    up: migration_20260701_060646_add_admin_announcement_header_footer_fields.up,
    down: migration_20260701_060646_add_admin_announcement_header_footer_fields.down,
    name: '20260701_060646_add_admin_announcement_header_footer_fields',
  },
  {
    up: migration_20260701_074608_add_promo_tab_tracking.up,
    down: migration_20260701_074608_add_promo_tab_tracking.down,
    name: '20260701_074608_add_promo_tab_tracking',
  },
  {
    up: migration_20260705_082504_add_promo_tab_target.up,
    down: migration_20260705_082504_add_promo_tab_target.down,
    name: '20260705_082504_add_promo_tab_target',
  },
  {
    up: migration_20260707_062250_add_json_pages.up,
    down: migration_20260707_062250_add_json_pages.down,
    name: '20260707_062250_add_json_pages',
  },
  {
    up: migration_20260707_062251_seed_json_pages_rbac.up,
    down: migration_20260707_062251_seed_json_pages_rbac.down,
    name: '20260707_062251_seed_json_pages_rbac',
  },
  {
    up: migration_20260709_085614_add_delete_user_action_option.up,
    down: migration_20260709_085614_add_delete_user_action_option.down,
    name: '20260709_085614_add_delete_user_action_option',
  },
  {
    up: migration_20260727_083400_extend_viewer_role_read_permissions.up,
    down: migration_20260727_083400_extend_viewer_role_read_permissions.down,
    name: '20260727_083400_extend_viewer_role_read_permissions',
  },
  {
    up: migration_20260921_024405_add_payload_3_90_auth_fields.up,
    down: migration_20260921_024405_add_payload_3_90_auth_fields.down,
    name: '20260921_024405_add_payload_3_90_auth_fields',
  },
  {
    up: migration_20260929_104359_add_audio_player_list_to_promo_content.up,
    down: migration_20260929_104359_add_audio_player_list_to_promo_content.down,
    name: '20260929_104359_add_audio_player_list_to_promo_content',
  },
]
