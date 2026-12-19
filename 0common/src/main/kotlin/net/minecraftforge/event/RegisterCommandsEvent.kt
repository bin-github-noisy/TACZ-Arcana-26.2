package net.minecraftforge.event

import com.mojang.brigadier.CommandDispatcher
import net.minecraft.commands.CommandSourceStack
import group.taczexpands.common.eventbus.Event

class RegisterCommandsEvent(val dispatcher: CommandDispatcher<CommandSourceStack>) : Event()
