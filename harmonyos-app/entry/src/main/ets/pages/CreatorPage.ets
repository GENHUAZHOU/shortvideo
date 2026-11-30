import router from '@ohos.router';
import { promptAction } from '@kit.ArkUI';
import { ProfileViewModel } from '../viewmodels/ProfileViewModel';
import { DateUtil } from '../utils/DateUtil';
import { AppBar } from '../components/AppBar';

// 创作者中心：数据概览 + 创作工具入口
@Entry
@Component
struct CreatorPage {
  @State vm: ProfileViewModel = new ProfileViewModel();

  aboutToAppear(): void {
    this.vm.loadCreatorStats();
  }

  @Builder
  StatCard(label: string, value: string) {
    Column({ space: 6 }) {
      Text(value)
        .fontSize(18)
        .fontWeight(FontWeight.Bold)
        .fontColor('#FF222222')
      Text(label)
        .fontSize(12)
        .fontColor('#FF999999')
    }
    .width('46%')
    .padding(16)
    .backgroundColor('#FFF7F7F7')
    .borderRadius(8)
  }

  @Builder
  ToolRow(title: string, subtitle: string, target: string) {
    Row() {
      Column({ space: 4 }) {
        Text(title)
          .fontSize(14)
          .fontColor('#FF222222')
        Text(subtitle)
          .fontSize(11)
          .fontColor('#FF999999')
      }
      .alignItems(HorizontalAlign.Start)
      .layoutWeight(1)
      Text('>')
        .fontSize(18)
        .fontColor('#FFCCCCCC')
    }
    .width('100%')
    .padding({ left: 16, right: 16, top: 14, bottom: 14 })
    .onClick(() => {
      if (target.length > 0) {
        router.pushUrl({ url: target });
      } else {
        promptAction.showToast({ message: `${title}功能建设中` });
      }
    })
  }

  build() {
    Column() {
      AppBar({ title: '创作者中心' })

      Scroll() {
        Column({ space: 12 }) {
          Text('近7日数据')
            .fontSize(14)
            .fontWeight(FontWeight.Bold)
            .width('100%')
          Flex({ wrap: FlexWrap.Wrap, justifyContent: FlexAlign.SpaceBetween }) {
            this.StatCard('播放量', DateUtil.formatCount(this.vm.stats ? this.vm.stats.playCount : 0))
            this.StatCard('获赞', DateUtil.formatCount(this.vm.stats ? this.vm.stats.likeCount : 0))
            this.StatCard('新增粉丝', DateUtil.formatCount(this.vm.stats ? this.vm.stats.followerCount : 0))
            this.StatCard('创作收益', `¥${this.vm.stats ? this.vm.stats.income.toFixed(2) : '0.00'}`)
          }
          .width('100%')

          Text('创作工具')
            .fontSize(14)
            .fontWeight(FontWeight.Bold)
            .width('100%')
            .margin({ top: 8 })
          Column() {
            this.ToolRow('发布视频', '记录并分享你的作品', 'pages/PublishPage')
            this.ToolRow('作品管理', '查看已发布内容与数据', 'pages/ProfilePage')
            this.ToolRow('数据分析', '播放与互动趋势', '')
            this.ToolRow('收益中心', '收益明细与提现', '')
            this.ToolRow('消息通知', '互动与系统消息', 'pages/MessagePage')
          }
          .width('100%')
          .backgroundColor('#FFFFFFFF')
          .borderRadius(8)
        }
        .width('100%')
        .padding(16)
      }
      .layoutWeight(1)
    }
    .width('100%')
    .height('100%')
    .backgroundColor('#FFF7F7F7')
  }
}
