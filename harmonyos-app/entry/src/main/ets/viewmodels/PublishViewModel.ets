import { photoAccessHelper } from '@kit.MediaLibraryKit';
import { cameraPicker } from '@kit.CameraKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { PublishState } from '../common/Constants';
import { PublishParams } from '../models/Video';
import videoApi from '../api/VideoApi';

// 发布 ViewModel：选视频/拍摄/填写描述/上传
@Observed
export class PublishViewModel {
  @Track videoUri: string = '';
  @Track coverUri: string = '';
  @Track desc: string = '';
  @Track topics: string[] = [];
  @Track progress: number = 0;
  @Track state: PublishState = PublishState.IDLE;
  @Track errorMsg: string = '';

  // 从相册选择视频
  async selectVideo(): Promise<void> {
    try {
      const picker = new photoAccessHelper.PhotoViewPicker();
      const result = await picker.select({
        MIMEType: photoAccessHelper.PhotoViewMIMETypes.VIDEO_TYPE,
        maxSelectNumber: 1
      });
      if (result.photoUris.length > 0) {
        this.videoUri = result.photoUris[0];
        this.state = PublishState.SELECTED;
        this.errorMsg = '';
      }
    } catch (error) {
      this.errorMsg = `选择视频失败: ${(error as BusinessError).message}`;
    }
  }

  // 调用系统相机拍摄
  async takeVideo(): Promise<void> {
    try {
      const result = await cameraPicker.pick(getContext(), [cameraPicker.PickerMediaType.VIDEO]);
      this.videoUri = result.resultUri;
      this.state = PublishState.SELECTED;
      this.errorMsg = '';
    } catch (error) {
      this.errorMsg = `拍摄失败: ${(error as BusinessError).message}`;
    }
  }

  addTopic(topic: string): void {
    const value = topic.trim();
    if (value.length > 0 && !this.topics.includes(value)) {
      this.topics = this.topics.concat(value);
    }
  }

  removeTopic(topic: string): void {
    this.topics = this.topics.filter((item: string) => item !== topic);
  }

  // 提交发布
  async publish(): Promise<boolean> {
    if (this.videoUri.length === 0) {
      this.errorMsg = '请先选择或拍摄视频';
      return false;
    }
    this.state = PublishState.UPLOADING;
    this.progress = 0;
    const params: PublishParams = {
      videoUri: this.videoUri,
      coverUri: this.coverUri,
      desc: this.desc,
      topicList: this.topics,
      latitude: 0,
      longitude: 0
    };
    const timer = setInterval(() => {
      if (this.progress < 90) {
        this.progress += 10;
      }
    }, 200);
    const result = await videoApi.publishVideo(params);
    clearInterval(timer);
    if (result.isSuccess()) {
      this.progress = 100;
      this.state = PublishState.SUCCESS;
      return true;
    }
    this.state = PublishState.FAILED;
    this.errorMsg = result.message;
    return false;
  }

  reset(): void {
    this.videoUri = '';
    this.coverUri = '';
    this.desc = '';
    this.topics = [];
    this.progress = 0;
    this.state = PublishState.IDLE;
    this.errorMsg = '';
  }
}
