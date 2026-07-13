package com.firewood.network;

import com.firewood.Firewood;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SplitLogResultPayload(BlockPos pos, float markerPosition) implements CustomPacketPayload {
	public static final Identifier PACKET_ID = Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "split_log_result");
	public static final CustomPacketPayload.Type<SplitLogResultPayload> TYPE = new CustomPacketPayload.Type<>(PACKET_ID);

	public static final StreamCodec<RegistryFriendlyByteBuf, SplitLogResultPayload> CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC,
			SplitLogResultPayload::pos,
			ByteBufCodecs.FLOAT,
			SplitLogResultPayload::markerPosition,
			SplitLogResultPayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
