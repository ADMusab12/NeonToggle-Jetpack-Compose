NeonToggle — Jetpack Compose

12 neon toggle switches with glow, gradients & spring animation — built in pure Compose, no libraries.
<br> <p align="center"> <img src="![Screen_recording_20260331_095009](https://github.com/user-attachments/assets/7ef94ae4-bb63-4c85-9136-74f4bab495e0)
" alt="NeonToggle Preview" width="320"/> </p> <br> 
Usage
var checked by remember { mutableStateOf(false) }

NeonToggle(
    checked = checked,
    onCheckedChange = { checked = it },
    style = ToggleStyle.CYAN_ORANGE_DARK
)
Styles
CYAN_ORANGE_DARK  •  WHITE_CYAN_PURPLE  •  BLACK_ORANGE_LARGE  •  BLACK_CYAN_LARGE
DARK_METALLIC_PINK  •  WHITE_ORANGE_TEAL  •  TEXTURED_CYAN_PURPLE  •  DARK_RED_ORANGE
NAVY_SMALL_CYAN  •  BLACK_ORANGE_MINIMAL  •  AMBER_GLOW_DARK  •  BLACK_AMBER_BOLD
