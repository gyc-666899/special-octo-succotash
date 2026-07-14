import { createApp } from 'vue'
import {
  Button,
  Cell,
  Checkbox,
  Empty,
  Field,
  Form,
  Icon,
  List,
  NavBar,
  NoticeBar,
  Picker,
  Popup,
  PullRefresh,
  Search,
  Tab,
  Tabbar,
  TabbarItem,
  Tabs,
  Tag,
  Uploader
} from 'vant'
import 'vant/es/button/style'
import 'vant/es/cell/style'
import 'vant/es/checkbox/style'
import 'vant/es/empty/style'
import 'vant/es/field/style'
import 'vant/es/form/style'
import 'vant/es/icon/style'
import 'vant/es/list/style'
import 'vant/es/nav-bar/style'
import 'vant/es/notice-bar/style'
import 'vant/es/picker/style'
import 'vant/es/popup/style'
import 'vant/es/pull-refresh/style'
import 'vant/es/search/style'
import 'vant/es/tab/style'
import 'vant/es/tabbar/style'
import 'vant/es/tabbar-item/style'
import 'vant/es/tabs/style'
import 'vant/es/tag/style'
import 'vant/es/uploader/style'
import App from './App.vue'
import router from './router'
import { installI18n } from './utils/i18n'
import { initMonitor } from './utils/monitor'
import './assets/styles.css'
import './assets/ui-kit.css'

const app = createApp(App)

app.use(Button)
app.use(Cell)
app.use(Checkbox)
app.use(Empty)
app.use(Field)
app.use(Form)
app.use(Icon)
app.use(List)
app.use(NavBar)
app.use(NoticeBar)
app.use(Picker)
app.use(Popup)
app.use(PullRefresh)
app.use(Search)
app.use(Tab)
app.use(Tabbar)
app.use(TabbarItem)
app.use(Tabs)
app.use(Tag)
app.use(Uploader)
app.use(router)

installI18n(app)
initMonitor()

app.mount('#app')
