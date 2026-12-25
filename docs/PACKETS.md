# Пакеты Minecraft Java 1.21.11 · протокол 774

[Как читать байты и поля пакетов Catr](PROTOCOL.md) · [Мир, запуск и API](../README.md)

Номер имеет смысл только вместе с этапом соединения и направлением. В таблицах даны десятичное и шестнадцатеричное значения ID. В сети ID кодируется VarInt. Для ID от 128 запись в столбце HEX не совпадает с последовательностью байтов в TCP.

Имена и номера взяты из отчёта `reports/packets.json`, созданного локальным генератором данных Mojang 1.21.11. Указатель охватывает весь протокол. В [описании реализации](PROTOCOL.md) перечислены пакеты, которые использует Catr.

## Handshake

### Клиент → сервер · handshake

| ID | HEX | Имя |
|---:|---:|---|
| 0 | 0x00 | `minecraft:intention` |

## Status

### Клиент → сервер · status

| ID | HEX | Имя |
|---:|---:|---|
| 0 | 0x00 | `minecraft:status_request` |
| 1 | 0x01 | `minecraft:ping_request` |

### Сервер → клиент · status

| ID | HEX | Имя |
|---:|---:|---|
| 0 | 0x00 | `minecraft:status_response` |
| 1 | 0x01 | `minecraft:pong_response` |

## Login

### Клиент → сервер · login

| ID | HEX | Имя |
|---:|---:|---|
| 0 | 0x00 | `minecraft:hello` |
| 1 | 0x01 | `minecraft:key` |
| 2 | 0x02 | `minecraft:custom_query_answer` |
| 3 | 0x03 | `minecraft:login_acknowledged` |
| 4 | 0x04 | `minecraft:cookie_response` |

### Сервер → клиент · login

| ID | HEX | Имя |
|---:|---:|---|
| 0 | 0x00 | `minecraft:login_disconnect` |
| 1 | 0x01 | `minecraft:hello` |
| 2 | 0x02 | `minecraft:login_finished` |
| 3 | 0x03 | `minecraft:login_compression` |
| 4 | 0x04 | `minecraft:custom_query` |
| 5 | 0x05 | `minecraft:cookie_request` |

## Configuration

### Клиент → сервер · configuration

| ID | HEX | Имя |
|---:|---:|---|
| 0 | 0x00 | `minecraft:client_information` |
| 1 | 0x01 | `minecraft:cookie_response` |
| 2 | 0x02 | `minecraft:custom_payload` |
| 3 | 0x03 | `minecraft:finish_configuration` |
| 4 | 0x04 | `minecraft:keep_alive` |
| 5 | 0x05 | `minecraft:pong` |
| 6 | 0x06 | `minecraft:resource_pack` |
| 7 | 0x07 | `minecraft:select_known_packs` |
| 8 | 0x08 | `minecraft:custom_click_action` |
| 9 | 0x09 | `minecraft:accept_code_of_conduct` |

### Сервер → клиент · configuration

| ID | HEX | Имя |
|---:|---:|---|
| 0 | 0x00 | `minecraft:cookie_request` |
| 1 | 0x01 | `minecraft:custom_payload` |
| 2 | 0x02 | `minecraft:disconnect` |
| 3 | 0x03 | `minecraft:finish_configuration` |
| 4 | 0x04 | `minecraft:keep_alive` |
| 5 | 0x05 | `minecraft:ping` |
| 6 | 0x06 | `minecraft:reset_chat` |
| 7 | 0x07 | `minecraft:registry_data` |
| 8 | 0x08 | `minecraft:resource_pack_pop` |
| 9 | 0x09 | `minecraft:resource_pack_push` |
| 10 | 0x0A | `minecraft:store_cookie` |
| 11 | 0x0B | `minecraft:transfer` |
| 12 | 0x0C | `minecraft:update_enabled_features` |
| 13 | 0x0D | `minecraft:update_tags` |
| 14 | 0x0E | `minecraft:select_known_packs` |
| 15 | 0x0F | `minecraft:custom_report_details` |
| 16 | 0x10 | `minecraft:server_links` |
| 17 | 0x11 | `minecraft:clear_dialog` |
| 18 | 0x12 | `minecraft:show_dialog` |
| 19 | 0x13 | `minecraft:code_of_conduct` |

## Play

### Клиент → сервер · play

| ID | HEX | Имя |
|---:|---:|---|
| 0 | 0x00 | `minecraft:accept_teleportation` |
| 1 | 0x01 | `minecraft:block_entity_tag_query` |
| 2 | 0x02 | `minecraft:bundle_item_selected` |
| 3 | 0x03 | `minecraft:change_difficulty` |
| 4 | 0x04 | `minecraft:change_game_mode` |
| 5 | 0x05 | `minecraft:chat_ack` |
| 6 | 0x06 | `minecraft:chat_command` |
| 7 | 0x07 | `minecraft:chat_command_signed` |
| 8 | 0x08 | `minecraft:chat` |
| 9 | 0x09 | `minecraft:chat_session_update` |
| 10 | 0x0A | `minecraft:chunk_batch_received` |
| 11 | 0x0B | `minecraft:client_command` |
| 12 | 0x0C | `minecraft:client_tick_end` |
| 13 | 0x0D | `minecraft:client_information` |
| 14 | 0x0E | `minecraft:command_suggestion` |
| 15 | 0x0F | `minecraft:configuration_acknowledged` |
| 16 | 0x10 | `minecraft:container_button_click` |
| 17 | 0x11 | `minecraft:container_click` |
| 18 | 0x12 | `minecraft:container_close` |
| 19 | 0x13 | `minecraft:container_slot_state_changed` |
| 20 | 0x14 | `minecraft:cookie_response` |
| 21 | 0x15 | `minecraft:custom_payload` |
| 22 | 0x16 | `minecraft:debug_subscription_request` |
| 23 | 0x17 | `minecraft:edit_book` |
| 24 | 0x18 | `minecraft:entity_tag_query` |
| 25 | 0x19 | `minecraft:interact` |
| 26 | 0x1A | `minecraft:jigsaw_generate` |
| 27 | 0x1B | `minecraft:keep_alive` |
| 28 | 0x1C | `minecraft:lock_difficulty` |
| 29 | 0x1D | `minecraft:move_player_pos` |
| 30 | 0x1E | `minecraft:move_player_pos_rot` |
| 31 | 0x1F | `minecraft:move_player_rot` |
| 32 | 0x20 | `minecraft:move_player_status_only` |
| 33 | 0x21 | `minecraft:move_vehicle` |
| 34 | 0x22 | `minecraft:paddle_boat` |
| 35 | 0x23 | `minecraft:pick_item_from_block` |
| 36 | 0x24 | `minecraft:pick_item_from_entity` |
| 37 | 0x25 | `minecraft:ping_request` |
| 38 | 0x26 | `minecraft:place_recipe` |
| 39 | 0x27 | `minecraft:player_abilities` |
| 40 | 0x28 | `minecraft:player_action` |
| 41 | 0x29 | `minecraft:player_command` |
| 42 | 0x2A | `minecraft:player_input` |
| 43 | 0x2B | `minecraft:player_loaded` |
| 44 | 0x2C | `minecraft:pong` |
| 45 | 0x2D | `minecraft:recipe_book_change_settings` |
| 46 | 0x2E | `minecraft:recipe_book_seen_recipe` |
| 47 | 0x2F | `minecraft:rename_item` |
| 48 | 0x30 | `minecraft:resource_pack` |
| 49 | 0x31 | `minecraft:seen_advancements` |
| 50 | 0x32 | `minecraft:select_trade` |
| 51 | 0x33 | `minecraft:set_beacon` |
| 52 | 0x34 | `minecraft:set_carried_item` |
| 53 | 0x35 | `minecraft:set_command_block` |
| 54 | 0x36 | `minecraft:set_command_minecart` |
| 55 | 0x37 | `minecraft:set_creative_mode_slot` |
| 56 | 0x38 | `minecraft:set_jigsaw_block` |
| 57 | 0x39 | `minecraft:set_structure_block` |
| 58 | 0x3A | `minecraft:set_test_block` |
| 59 | 0x3B | `minecraft:sign_update` |
| 60 | 0x3C | `minecraft:swing` |
| 61 | 0x3D | `minecraft:teleport_to_entity` |
| 62 | 0x3E | `minecraft:test_instance_block_action` |
| 63 | 0x3F | `minecraft:use_item_on` |
| 64 | 0x40 | `minecraft:use_item` |
| 65 | 0x41 | `minecraft:custom_click_action` |

### Сервер → клиент · play

| ID | HEX | Имя |
|---:|---:|---|
| 0 | 0x00 | `minecraft:bundle_delimiter` |
| 1 | 0x01 | `minecraft:add_entity` |
| 2 | 0x02 | `minecraft:animate` |
| 3 | 0x03 | `minecraft:award_stats` |
| 4 | 0x04 | `minecraft:block_changed_ack` |
| 5 | 0x05 | `minecraft:block_destruction` |
| 6 | 0x06 | `minecraft:block_entity_data` |
| 7 | 0x07 | `minecraft:block_event` |
| 8 | 0x08 | `minecraft:block_update` |
| 9 | 0x09 | `minecraft:boss_event` |
| 10 | 0x0A | `minecraft:change_difficulty` |
| 11 | 0x0B | `minecraft:chunk_batch_finished` |
| 12 | 0x0C | `minecraft:chunk_batch_start` |
| 13 | 0x0D | `minecraft:chunks_biomes` |
| 14 | 0x0E | `minecraft:clear_titles` |
| 15 | 0x0F | `minecraft:command_suggestions` |
| 16 | 0x10 | `minecraft:commands` |
| 17 | 0x11 | `minecraft:container_close` |
| 18 | 0x12 | `minecraft:container_set_content` |
| 19 | 0x13 | `minecraft:container_set_data` |
| 20 | 0x14 | `minecraft:container_set_slot` |
| 21 | 0x15 | `minecraft:cookie_request` |
| 22 | 0x16 | `minecraft:cooldown` |
| 23 | 0x17 | `minecraft:custom_chat_completions` |
| 24 | 0x18 | `minecraft:custom_payload` |
| 25 | 0x19 | `minecraft:damage_event` |
| 26 | 0x1A | `minecraft:debug/block_value` |
| 27 | 0x1B | `minecraft:debug/chunk_value` |
| 28 | 0x1C | `minecraft:debug/entity_value` |
| 29 | 0x1D | `minecraft:debug/event` |
| 30 | 0x1E | `minecraft:debug_sample` |
| 31 | 0x1F | `minecraft:delete_chat` |
| 32 | 0x20 | `minecraft:disconnect` |
| 33 | 0x21 | `minecraft:disguised_chat` |
| 34 | 0x22 | `minecraft:entity_event` |
| 35 | 0x23 | `minecraft:entity_position_sync` |
| 36 | 0x24 | `minecraft:explode` |
| 37 | 0x25 | `minecraft:forget_level_chunk` |
| 38 | 0x26 | `minecraft:game_event` |
| 39 | 0x27 | `minecraft:game_test_highlight_pos` |
| 40 | 0x28 | `minecraft:mount_screen_open` |
| 41 | 0x29 | `minecraft:hurt_animation` |
| 42 | 0x2A | `minecraft:initialize_border` |
| 43 | 0x2B | `minecraft:keep_alive` |
| 44 | 0x2C | `minecraft:level_chunk_with_light` |
| 45 | 0x2D | `minecraft:level_event` |
| 46 | 0x2E | `minecraft:level_particles` |
| 47 | 0x2F | `minecraft:light_update` |
| 48 | 0x30 | `minecraft:login` |
| 49 | 0x31 | `minecraft:map_item_data` |
| 50 | 0x32 | `minecraft:merchant_offers` |
| 51 | 0x33 | `minecraft:move_entity_pos` |
| 52 | 0x34 | `minecraft:move_entity_pos_rot` |
| 53 | 0x35 | `minecraft:move_minecart_along_track` |
| 54 | 0x36 | `minecraft:move_entity_rot` |
| 55 | 0x37 | `minecraft:move_vehicle` |
| 56 | 0x38 | `minecraft:open_book` |
| 57 | 0x39 | `minecraft:open_screen` |
| 58 | 0x3A | `minecraft:open_sign_editor` |
| 59 | 0x3B | `minecraft:ping` |
| 60 | 0x3C | `minecraft:pong_response` |
| 61 | 0x3D | `minecraft:place_ghost_recipe` |
| 62 | 0x3E | `minecraft:player_abilities` |
| 63 | 0x3F | `minecraft:player_chat` |
| 64 | 0x40 | `minecraft:player_combat_end` |
| 65 | 0x41 | `minecraft:player_combat_enter` |
| 66 | 0x42 | `minecraft:player_combat_kill` |
| 67 | 0x43 | `minecraft:player_info_remove` |
| 68 | 0x44 | `minecraft:player_info_update` |
| 69 | 0x45 | `minecraft:player_look_at` |
| 70 | 0x46 | `minecraft:player_position` |
| 71 | 0x47 | `minecraft:player_rotation` |
| 72 | 0x48 | `minecraft:recipe_book_add` |
| 73 | 0x49 | `minecraft:recipe_book_remove` |
| 74 | 0x4A | `minecraft:recipe_book_settings` |
| 75 | 0x4B | `minecraft:remove_entities` |
| 76 | 0x4C | `minecraft:remove_mob_effect` |
| 77 | 0x4D | `minecraft:reset_score` |
| 78 | 0x4E | `minecraft:resource_pack_pop` |
| 79 | 0x4F | `minecraft:resource_pack_push` |
| 80 | 0x50 | `minecraft:respawn` |
| 81 | 0x51 | `minecraft:rotate_head` |
| 82 | 0x52 | `minecraft:section_blocks_update` |
| 83 | 0x53 | `minecraft:select_advancements_tab` |
| 84 | 0x54 | `minecraft:server_data` |
| 85 | 0x55 | `minecraft:set_action_bar_text` |
| 86 | 0x56 | `minecraft:set_border_center` |
| 87 | 0x57 | `minecraft:set_border_lerp_size` |
| 88 | 0x58 | `minecraft:set_border_size` |
| 89 | 0x59 | `minecraft:set_border_warning_delay` |
| 90 | 0x5A | `minecraft:set_border_warning_distance` |
| 91 | 0x5B | `minecraft:set_camera` |
| 92 | 0x5C | `minecraft:set_chunk_cache_center` |
| 93 | 0x5D | `minecraft:set_chunk_cache_radius` |
| 94 | 0x5E | `minecraft:set_cursor_item` |
| 95 | 0x5F | `minecraft:set_default_spawn_position` |
| 96 | 0x60 | `minecraft:set_display_objective` |
| 97 | 0x61 | `minecraft:set_entity_data` |
| 98 | 0x62 | `minecraft:set_entity_link` |
| 99 | 0x63 | `minecraft:set_entity_motion` |
| 100 | 0x64 | `minecraft:set_equipment` |
| 101 | 0x65 | `minecraft:set_experience` |
| 102 | 0x66 | `minecraft:set_health` |
| 103 | 0x67 | `minecraft:set_held_slot` |
| 104 | 0x68 | `minecraft:set_objective` |
| 105 | 0x69 | `minecraft:set_passengers` |
| 106 | 0x6A | `minecraft:set_player_inventory` |
| 107 | 0x6B | `minecraft:set_player_team` |
| 108 | 0x6C | `minecraft:set_score` |
| 109 | 0x6D | `minecraft:set_simulation_distance` |
| 110 | 0x6E | `minecraft:set_subtitle_text` |
| 111 | 0x6F | `minecraft:set_time` |
| 112 | 0x70 | `minecraft:set_title_text` |
| 113 | 0x71 | `minecraft:set_titles_animation` |
| 114 | 0x72 | `minecraft:sound_entity` |
| 115 | 0x73 | `minecraft:sound` |
| 116 | 0x74 | `minecraft:start_configuration` |
| 117 | 0x75 | `minecraft:stop_sound` |
| 118 | 0x76 | `minecraft:store_cookie` |
| 119 | 0x77 | `minecraft:system_chat` |
| 120 | 0x78 | `minecraft:tab_list` |
| 121 | 0x79 | `minecraft:tag_query` |
| 122 | 0x7A | `minecraft:take_item_entity` |
| 123 | 0x7B | `minecraft:teleport_entity` |
| 124 | 0x7C | `minecraft:test_instance_block_status` |
| 125 | 0x7D | `minecraft:ticking_state` |
| 126 | 0x7E | `minecraft:ticking_step` |
| 127 | 0x7F | `minecraft:transfer` |
| 128 | 0x80 | `minecraft:update_advancements` |
| 129 | 0x81 | `minecraft:update_attributes` |
| 130 | 0x82 | `minecraft:update_mob_effect` |
| 131 | 0x83 | `minecraft:update_recipes` |
| 132 | 0x84 | `minecraft:update_tags` |
| 133 | 0x85 | `minecraft:projectile_power` |
| 134 | 0x86 | `minecraft:custom_report_details` |
| 135 | 0x87 | `minecraft:server_links` |
| 136 | 0x88 | `minecraft:waypoint` |
| 137 | 0x89 | `minecraft:clear_dialog` |
| 138 | 0x8A | `minecraft:show_dialog` |


