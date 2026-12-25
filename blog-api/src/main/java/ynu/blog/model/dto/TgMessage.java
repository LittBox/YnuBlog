package ynu.blog.model.dto;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.NoArgsConstructor;


/**
 * Telegram新消息
 *
 * @date: 2022-01-24
 */
@NoArgsConstructor
@Data
public class TgMessage {
	@JsonProperty("update_id")
	private String updateId;
	private Message message;

	@NoArgsConstructor
	@Data
	public class Message {
		@JsonProperty("message_id")
		private String messageId;
		private From from;
		private Chat chat;
		private String date;
		private String text;

		@NoArgsConstructor
		@Data
		public class From {
			private String id;
			@JsonProperty("is_bot")
			private Boolean isBot;
			@JsonProperty("first_name")
			private String firstName;
			private String username;
			@JsonProperty("language_code")
			private String languageCode;
		}

		@NoArgsConstructor
		@Data
		public class Chat {
			private String id;
			@JsonProperty("first_name")
			private String firstName;
			private String username;
			private String type;
		}
	}
}
