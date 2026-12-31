package studio.autoverse.garage

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp

@Composable fun VehiclePicker() {
    val a=app
    val cars=a.g.cars
    val add={a.route("add")}
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(
        listOf(Color(0xffeaf1fb),Fog,Fog))).testTag("vehicle-picker")) {
        Row(Modifier.fillMaxWidth().padding(horizontal=20.dp).heightIn(min=76.dp),
            verticalAlignment=Alignment.CenterVertically) {
            Image(painterResource(R.drawable.av_mark),null,Modifier.size(35.dp))
            Gap(11)
            Txt("我的车辆",24,Ink,Bold,Modifier.weight(1f))
            Row(Modifier.clip(CircleShape).background(White.copy(.82f))
                .clickable { a.go(Page.GARAGE) }.padding(horizontal=14.dp,vertical=11.dp),
                verticalAlignment=Alignment.CenterVertically) {
                Glyph(Icons.Outlined.Tune,size=18,color=Ink)
                Gap(5)
                Txt("管理",14,Ink,Medium)
            }
        }
        if(cars.isEmpty()) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal=30.dp,vertical=18.dp),
                verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally) {
                EmptyGarage()
                Gap(22)
                Txt("请添加车辆",25,Ink,Bold)
                Gap(8)
                Txt("添加后，点选车辆即可切换",15,Muted)
                Gap(28)
                Box(Modifier.widthIn(max=280.dp)) { Action("添加车辆",Icons.Outlined.Add,Blue,White,add) }
            }
            Box(Modifier.padding(bottom=22.dp)){ Note() }
        } else {
            val list=rememberLazyListState()
            // Reveal newly added cars even when favourites occupy the first screen.
            LaunchedEffect(cars.size) {
                val index=cars.indexOfFirst { it.id==a.g.selected }
                if(index>=0 && list.layoutInfo.visibleItemsInfo.none { it.index==index })
                    list.scrollToItem(index)
            }
            LazyColumn(Modifier.weight(1f).fillMaxWidth(),state=list,
                contentPadding=PaddingValues(start=18.dp,end=18.dp,top=6.dp,bottom=16.dp),
                verticalArrangement=Arrangement.spacedBy(14.dp)) {
                items(cars,key={it.id}) { v -> VehicleCard(v,a.g.displayNames.getValue(v.id)) }
            }
            Box(Modifier.padding(horizontal=18.dp,vertical=14.dp)){
                Action("添加车辆",Icons.Outlined.Add,Blue,White,add)
            }
        }
    }
}

@Composable private fun VehicleCard(v:Vehicle,title:String) {
    val a=app
    val current=v.id==a.g.selected
    val shape=RoundedCornerShape(22.dp)
    val accent=tints[v.brand.ordinal]
    Column(Modifier.fillMaxWidth().clip(shape)
        .background(Brush.linearGradient(listOf(White,accent.copy(.52f))))
        .border(1.dp,if(current) Blue.copy(.48f) else White,shape)
        .clickable(enabled=!a.g.saving,onClickLabel="打开车辆"){a.openVehicle(v)}
        .semantics { selected=current }.testTag("vehicle-"+v.id)
        .padding(start=18.dp,end=14.dp,top=16.dp,bottom=10.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Emblem(v.brand)
            Gap(10)
            Column(Modifier.weight(1f)) {
                Txt(title,19,Ink,Bold,lines=2)
                Txt(if(v.nickname==v.model.name) v.brand.cn else v.brand.cn+" · "+v.model.name,13,Muted,lines=1)
            }
            if(v.favorite) Glyph(Icons.Outlined.Star,size=19,color=Color(0xffdf9400))
            if(current) {
                Gap(5)
                Txt("当前",12,Blue,Medium,Modifier.background(White.copy(.88f),CircleShape)
                    .padding(horizontal=10.dp,vertical=4.dp))
            }
            Glyph(Icons.Outlined.ChevronRight,size=21,color=Muted)
        }
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(.36f)) {
                if(v.plate.isNotBlank()) {
                    Txt(v.plate,13,Ink,Medium,lines=2)
                    Gap(5)
                }
                Txt(if(v.aircraft) (if(v.engine)"运行中" else "已停机") else "${v.range} km",19,Ink,Bold,lines=1)
                Gap(4)
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Glyph(if(v.aircraft)Icons.Outlined.Flight else if(v.locked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,size=14,color=Muted)
                    Gap(4)
                    Txt(if(v.aircraft)v.viewLabel else v.lockText,12,Muted)
                }
            }
            CarImage(v.model,Modifier.weight(.64f).aspectRatio(2f),v.paint,v.side)
        }
    }
}

@Composable private fun EmptyGarage() {
    Canvas(Modifier.widthIn(max=240.dp).fillMaxWidth().aspectRatio(240f/156)) {
        scale(size.width/240f,pivot=Offset.Zero) {
            val pale=Color(0xffdae7fb)
            val trim=Color(0xff749cec)
            drawCircle(pale,74f,Offset(120f,78f))
            drawOval(Color(0xffcbdcf6),Offset(15f,123f),Size(210f,22f))
            drawRoundRect(Brush.verticalGradient(listOf(White,Color(0xffe8f0ff)),24f,132f),
                Offset(51f,47f),Size(138f,86f),CornerRadius(8f))
            val roof=Path().apply { moveTo(43f,58f);lineTo(120f,20f);lineTo(197f,58f) }
            drawPath(roof,White)
            drawPath(roof,Blue,style=Stroke(8f,cap=StrokeCap.Round,join=StrokeJoin.Round))
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xff87abef),Color(0xffb9d2fe)),62f,134f),
                Offset(67f,61f),Size(106f,72f),CornerRadius(5f))
            for(y in listOf(72f,81f,90f))
                drawLine(White.copy(.55f),Offset(69f,y),Offset(171f,y),2f)
            drawRoundRect(Color(0xff436fc1),Offset(67f,99f),Size(106f,34f),CornerRadius(3f))
            drawRoundRect(Blue,Offset(108f,43f),Size(24f,5f),CornerRadius(3f))
            for(x in listOf(28f,212f)) {
                drawLine(trim,Offset(x-5f,84f),Offset(x+5f,84f),2f)
                drawLine(trim,Offset(x,79f),Offset(x,89f),2f)
            }
            drawCircle(Blue,24f,Offset(176f,114f))
            drawCircle(White,24f,Offset(176f,114f),style=Stroke(4f))
            drawLine(White,Offset(166f,114f),Offset(186f,114f),4f,StrokeCap.Round)
            drawLine(White,Offset(176f,104f),Offset(176f,124f),4f,StrokeCap.Round)
        }
    }
}
