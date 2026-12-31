package studio.autoverse.garage

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.ceil

fun clock(at:Long, pattern:String="MM/dd  HH:mm"):String =
    Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern(pattern))

object VehicleSimulator {
    fun apply(v:Vehicle,cmd:Cmd,value:Int=0,now:Long=System.currentTimeMillis()):Vehicle = with(v) {
        require(supports(cmd)) { "当前车型不支持此功能" }
        if(aircraft && cmd in listOf(Cmd.ENGINE,Cmd.DOOR,Cmd.FRONT)){
            // The aircraft shares the garage record. Door and front light store canopy and lighting.
            val changed=when(cmd){
                Cmd.ENGINE->{ require(!door || engine){"请先关闭舱盖"}; copy(engine=!engine) }
                Cmd.DOOR->{ require(!engine || door){"请先关闭引擎"}; copy(door=!door) }
                else->copy(fogFront=!fogFront)
            }
            return changed.copy(updated=now,log=("${clock(now)}|${action(cmd)}\n"+log).trim().lines().take(40).joinToString("\n"))
        }
        val next=when(cmd) {
            Cmd.LOCK->{
                require(locked || (!door && !trunk && !engine)) { "请先关好车门、后备箱并关闭动力" }
                copy(locked=!locked)
            }
            Cmd.DOOR,Cmd.TRUNK->{
                require(!locked) { "请先解锁车辆" }
                if(cmd==Cmd.DOOR) copy(door=!door) else copy(trunk=!trunk)
            }
            Cmd.WINDOW->copy(windows=if(windows==0)2 else 0)
            Cmd.VENT->copy(windows=if(windows==1)0 else 1)
            Cmd.ROOF->copy(roofOpen=!roofOpen)
            Cmd.ENGINE->{
                require(!locked){"请先解锁车辆"}
                require(engine || range>0){"请先补充能源"}
                copy(engine=!engine)
            }
            Cmd.HORN,Cmd.FLASH->this
            Cmd.AC->copy(ac=!ac)
            Cmd.TEMP->copy(temp=(temp+value).coerceIn(16,30))
            Cmd.FAN->copy(fan=(fan+value).coerceIn(1,7))
            Cmd.AIR->copy(direction=value.coerceIn(0,3))
            Cmd.LOOP->copy(recirculate=!recirculate)
            Cmd.HEAT->copy(heat=(heat+1)%4,cool=0)
            Cmd.COOL->copy(cool=(cool+1)%4,heat=0)
            Cmd.FRONT->copy(fogFront=!fogFront)
            Cmd.REAR->copy(fogRear=!fogRear)
            Cmd.TIRE->copy(lowTire=!lowTire)
            Cmd.CHARGE->copy(battery=100)
            Cmd.REFUEL->copy(fuel=100)
            Cmd.DRIVE->{
                require(!door && !trunk && !lowTire){"请先关好车门、后备箱并检查胎压"}
                val electric=(battery?:0)*model.electricKm/100.0
                require(electric+(fuel?:0)*model.gasKm/100.0>=20.0){"续航不足，请先补充能源"}
                val entry=clock(now)+"|20|"+(22+mileage%13)
                copy(mileage=mileage+20,
                    battery=battery?.let{(it-ceil(minOf(electric,20.0)*100/model.electricKm).toInt()).coerceAtLeast(0)},
                    fuel=fuel?.let{(it-ceil((20.0-electric).coerceAtLeast(0.0)*100/model.gasKm).toInt()).coerceAtLeast(0)},
                    trips=(entry+"\n"+trips).trim().lines().take(30).joinToString("\n"))
            }
        }
        val result=when(cmd){
            Cmd.DOOR -> if(next.door)"打开车门" else "关闭车门"
            Cmd.TRUNK -> if(next.trunk)"打开后备箱" else "关闭后备箱"
            Cmd.ROOF -> if(next.roofOpen)"打开天窗" else "关闭天窗"
            Cmd.TEMP -> "设定温度 ${next.temp}°C"
            Cmd.FAN -> "设定风量 ${next.fan} 档"
            Cmd.AIR -> "风向 · ${directions[next.direction]}"
            Cmd.HEAT -> "座椅加热 · ${level(next.heat)}"
            Cmd.COOL -> "座椅通风 · ${level(next.cool)}"
            Cmd.LOOP -> if(next.recirculate)"切换内循环" else "切换外循环"
            Cmd.FRONT,Cmd.REAR -> (if(next.active(cmd)) "开启" else "关闭")+cmd.title
            else->action(cmd)
        }
        next.copy(updated=now, log=("${clock(now)}|$result\n"+log).trim().lines().take(40).joinToString("\n"))
    }
}
