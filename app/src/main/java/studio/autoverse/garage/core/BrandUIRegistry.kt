package studio.autoverse.garage

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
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
@Composable fun BrandUIRegistry(p:Page,b:Brand){
    when(p){
        Page.HOME,Page.STATUS,Page.CONTROL,Page.CLIMATE->when(b){
            Brand.BYD->when(p){Page.HOME->BYDHomeScreen();Page.STATUS->BYDStatusScreen();Page.CONTROL->BYDControlScreen();else->BYDAirConditionScreen()}
            Brand.MERCEDES->when(p){Page.HOME->MercedesHomeScreen();Page.STATUS->MercedesStatusScreen();Page.CONTROL->MercedesControlScreen();else->MercedesAirConditionScreen()}
            Brand.BMW->when(p){Page.HOME->BMWHomeScreen();Page.STATUS->BMWStatusScreen();Page.CONTROL->BMWControlScreen();else->BMWAirConditionScreen()}
            Brand.APOLLO->ApolloHome()
            Brand.AIR->FlightGallery()
            Brand.CHERY->when(p){Page.HOME->CheryHome();Page.STATUS->CheryStatus();Page.CONTROL->BYDControlScreen();else->CheryAir()}
            Brand.XIAOMI->when(p){Page.HOME->XiaomiHomeScreen();Page.STATUS->MercedesStatusScreen();Page.CONTROL->MercedesControlScreen();else->MercedesAirConditionScreen()}
            Brand.AUDI->when(p){Page.HOME->AudiHomeScreen();Page.STATUS->AudiStatusScreen();Page.CONTROL->AudiControlScreen();else->AudiAirConditionScreen()}
        }
        Page.INFO->VehicleInfo()
        Page.MESSAGES->Messages()
        Page.TRIPS->Trips()
        Page.TIRES->Tires()
        Page.ENERGY->Energy()
        else->Unit
    }
}
