package studio.autoverse.garage

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage

@Composable fun Emblem(b:Brand,ink:Color=Ink){
    if(b==Brand.BYD) Txt("BYD",17,ink,FontWeight.Black,tracking=1.2f)
    else if(b==Brand.CHERY) Image(androidx.compose.ui.res.painterResource(R.drawable.av_chery),null,Modifier.size(31.dp))
    else if(b==Brand.XIAOMI) Txt("mi",20,White,Bold,Modifier.background(Color(0xFFFF6900),RoundedCornerShape(8.dp)).padding(horizontal=5.dp))
    else Canvas(Modifier.size(if(b==Brand.AUDI)49.dp else 27.dp,27.dp)){
        val h=size.height
        val stroke=Stroke(h*.065f)
        when(b){
            Brand.MERCEDES->{
                drawCircle(ink,h*.46f,style=stroke)
                for(i in 0..2){
                    val angle=Math.PI*(2*i/3.0-.5)
                    val dx=kotlin.math.cos(angle).toFloat()
                    val dy=kotlin.math.sin(angle).toFloat()
                    drawPath(Path().apply{moveTo(center.x+dx*h*.46f,center.y+dy*h*.46f)
                        lineTo(center.x+dy*h*.072f,center.y-dx*h*.072f)
                        lineTo(center.x-dy*h*.072f,center.y+dx*h*.072f);close()},ink)
                }
            }
            Brand.BMW->{
                drawCircle(ink,h*.5f);drawCircle(White,h*.33f)
                listOf(0f,180f).forEach{drawArc(Color(0xFF288AD8),it,90f,true,Offset(h*.175f,h*.175f),Size(h*.65f,h*.65f))}
            }
            Brand.AUDI->for(i in 0..3) drawCircle(ink,h*.28f,Offset(h*(.32f+i*.39f),center.y),style=stroke)
            else->Unit
        }
    }
}
val tints=listOf(Color(0xFFB2E3E4),Color(0xFFB5C4D8),Color(0xFFAECFF5),Color(0xFFE3D4CA),Color(0xFFF2CBB7),Color(0xFFE2DFEF))

fun defaultCar(b:Brand)=if(b==Brand.BYD) BrandRepository.get("ocean") else if(b==Brand.MERCEDES) BrandRepository.get("maybach") else BrandRepository.all.first{it.brand==b}

@Composable fun Brands(adding:Boolean=false){
    val a=app
    PageBody {
        Row(Modifier.fillMaxWidth().height(65.dp),verticalAlignment=Alignment.CenterVertically){
            if(adding)Tool(Icons.AutoMirrored.Outlined.ArrowBack,"返回"){a.back()}
            Image(androidx.compose.ui.res.painterResource(R.drawable.av_mark),null,Modifier.size(31.dp))
            Gap(9);Txt("AutoVerse",20,Ink,Bold,Modifier.weight(1f),1,tracking=-.6f)
            if(!adding)Tool(Icons.Outlined.Garage,"我的车库"){a.go(Page.GARAGE)}
        }
        Gap(12);Txt(if(adding)"添加车辆" else "选择品牌",31,Ink,Bold)
        Gap(4);Txt(if(adding)"选择品牌后挑选车型" else "轻触品牌进入爱车首页",14,Muted)
        Gap(22)
        Brand.entries.forEachIndexed { i,b->
            val m=defaultCar(b)
            val tint=tints[i]
            Box(Modifier.fillMaxWidth().heightIn(min=126.dp).clip(RoundedCornerShape(21.dp))
                .background(Brush.linearGradient(listOf(White,tint.copy(.72f))))
                .clickable{if(adding)a.route("models/"+b.name) else a.vm.enter(b){a.reset()}}){
                Canvas(Modifier.matchParentSize()){
                    val c=Offset(size.width*.79f,size.height*1.14f)
                    drawCircle(White.copy(.24f),size.height*1.27f,c)
                    drawCircle(White.copy(.3f),size.height*1.1f,c,style=Stroke(1.dp.toPx()))
                }
                CarImage(m,Modifier.align(Alignment.CenterEnd).fillMaxWidth(.61f).aspectRatio(2f))
                Column(Modifier.padding(horizontal=19.dp,vertical=14.dp).fillMaxWidth(.46f)){
                    Box(Modifier.height(28.dp),contentAlignment=Alignment.CenterStart){Emblem(b)}
                    Gap(9)
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Txt(b.cn,21,Ink,Bold);Gap(3);Glyph(Icons.Outlined.ChevronRight,size=19,color=Ink)
                    }
                    Txt(b.title,12,Muted,Medium,lines=1)
                }
            }
            if(i<Brand.entries.lastIndex)Gap(12)
        }
        Note()
    }
}
@Composable fun Models(b:Brand){
    val a=app
    PageBody{
        Heading("选择车型"){Emblem(b)}
        Gap(6)
        BrandRepository.all.filter{it.brand==b}.forEach{m->
            Panel(pad=0,run={a.vm.add(m){a.reset()}}){
                Column(Modifier.background(Brush.verticalGradient(listOf(tints[b.ordinal].copy(.64f),White))).padding(18.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Txt(m.name,23,Ink,Bold,Modifier.weight(1f))
                        Txt(m.power.label,13,Color(b.accent),Medium,Modifier.background(White.copy(.85f),CircleShape).padding(horizontal=12.dp,vertical=5.dp))
                    }
                    Txt("${m.year?.let { "$it 款  ·  " }.orEmpty()}${m.trim}  ·  ${m.body}",13,Muted)
                    CarImage(m,Modifier.align(Alignment.CenterHorizontally).fillMaxWidth(.93f).aspectRatio(2f))
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                        Txt("${m.electricKm+m.gasKm} km 满续航",12,Muted,mod=Modifier.weight(1f))
                        Txt("加入车库",14,Blue,Bold);Gap(5);Glyph(Icons.AutoMirrored.Outlined.ArrowForward,size=18,color=Blue)
                    }
                }
            }
            Gap(16)
        }
    }
}
@Composable fun GarageScreen(){
    val a=app
    var deleting by rememberSaveable{mutableStateOf<String?>(null)}
    val target=a.g.cars.find{it.id==deleting}
    if(target!=null) AlertDialog(onDismissRequest={deleting=null},title={Txt("移除车辆？",20,Ink,Bold)},
        text={Txt("将同时删除「${target.nickname}」的本地设置和记录，无法撤销。")},
        dismissButton={TextButton(onClick={deleting=null}){Txt("取消")}},
        confirmButton={TextButton(onClick={
            a.vm.delete(target){deleting=null;if(a.g.cars.size==1)a.reset(Page.BRANDS)}
        }){Txt("确认移除",color=Color(0xFFC22436))}})
    PageBody{
        Heading("我的车库"){Txt("${a.g.cars.size} 辆",14,Muted)}
        Gap(12)
        Action("添加车辆",Icons.Outlined.Add){
            a.route("add")
        }
        Gap(16)
        Panel(pad=14){
            Row(verticalAlignment=Alignment.CenterVertically){
                Image(androidx.compose.ui.res.painterResource(a.g.desktopBrand.icon),null,Modifier.size(40.dp))
                Gap(12)
                Column(Modifier.weight(1f)){
                    Txt("桌面图标和名称跟随品牌",15,Ink,Bold)
                    Gap(3)
                    Txt(androidx.compose.ui.res.stringResource(a.g.desktopBrand.label),13,Muted)
                }
                Switch(checked=a.g.followBrand,onCheckedChange=a.vm::setFollowBrand,enabled=!a.g.saving,
                    modifier=Modifier.semantics{contentDescription="桌面图标和名称跟随品牌"})
            }
        }
        Gap(13)
        if(a.g.cars.isEmpty())Panel{Txt("车库还是空的",19,Ink,Bold);Gap(8);Txt("选择品牌和车型后，车辆会自动保存在这里。",14,Muted)}
        a.g.cars.forEach{v->
            Panel(pad=14,run={a.vm.select(v){a.reset()}}){
                Row(verticalAlignment=Alignment.CenterVertically){
                    CarImage(v.model,Modifier.fillMaxWidth(.4f).aspectRatio(2f),v.paint,v.side);Gap(8)
                    Column(Modifier.weight(1f)){
                        Txt(v.nickname,19,Ink,Bold,lines=1)
                        Txt(v.brand.cn+" · "+v.model.name,13,Muted)
                        if(v.plate.isNotBlank())Txt(v.plate,13,Muted)
                    }
                    Tool(if(v.favorite)Icons.Outlined.Star else Icons.Outlined.StarOutline,
                        if(v.favorite)"取消收藏" else "收藏",if(v.favorite)Color(0xFFF49F0A) else Muted){a.vm.favorite(v)}
                }
                if(v.brand==Brand.AUDI && a.g.followBrand){
                    Gap(8)
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        Txt("桌面名称",13,Muted)
                        listOf(Desktop.AUDI,Desktop.AUDI_SAIC).forEach { option->
                            val saic=option==Desktop.AUDI_SAIC
                            val chosen=saic==(v.id in a.g.saicIds)
                            FilterChip(selected=chosen,enabled=!a.g.saving,
                                onClick={if(!chosen)a.vm.setAudiLabel(v,saic)},
                                label={Txt(androidx.compose.ui.res.stringResource(option.label),13,if(chosen)Blue else Ink)})
                        }
                    }
                }
                Gap(8);Line()
                Row(verticalAlignment=Alignment.CenterVertically){
                    Txt(if(a.g.selected==v.id)"当前车辆" else "切换车辆",14,Blue,Bold)
                    Gap(12);Txt("${v.range} km · ${v.lockText}",13,Muted,mod=Modifier.weight(1f))
                    Tool(Icons.Outlined.Edit,"编辑车辆",Muted){a.vm.select(v){a.go(Page.INFO)}}
                    Tool(Icons.Outlined.DeleteOutline,"移除车辆",Muted){deleting=v.id}
                }
            }
            Gap(13)
        }
        Note()
    }
}
@Composable fun VehicleInfo(){
    val a=app
    val v=a.v
    val focus=LocalFocusManager.current
    val keyboard=LocalSoftwareKeyboardController.current
    var name by rememberSaveable{mutableStateOf(v.nickname)}
    var plate by rememberSaveable{mutableStateOf(v.plate)}
    var paint by rememberSaveable{mutableIntStateOf(v.paint)}
    PageBody{
        Heading("车辆信息")
        CarImage(v.model,Modifier.fillMaxWidth().aspectRatio(2f),paint,v.side)
        Panel{
            Txt(v.brand.cn+" "+v.model.name,20,sk.fg,Bold)
            Txt("${v.model.year?.let { "$it 款 · " }.orEmpty()}${v.model.trim} · ${v.model.power.label}",13,sk.dim)
            Gap(18);Txt("车身颜色 · "+paints[paint],14,sk.dim)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                listOf(0xFFE2E4E6,0xFF78B4EB,0xFFE2B57E,0xFFE35C64,0xFF535D71).forEachIndexed{i,c->
                    Box(Modifier.size(48.dp).clip(CircleShape).clickable{paint=i}.semantics{contentDescription=paints[i]}.padding(6.dp)
                        .border(2.dp,if(i==paint)sk.accent else Color.Transparent,CircleShape).padding(5.dp).background(Color(c),CircleShape))
                }
            }
            Gap(8)
            OutlinedTextField(name,{name=it.take(16)},Modifier.fillMaxWidth(),singleLine=true,label={Text("自定义名称")})
            Gap(10)
            OutlinedTextField(plate,{plate=it.take(12)},Modifier.fillMaxWidth(),singleLine=true,label={Text("车牌号码（选填）")})
        }
        Gap(16)
        Action("保存设置"){
            focus.clearFocus(force=true)
            keyboard?.hide()
            a.vm.edit(name,plate,paint){a.back()}
        }
        Note()
    }
}
