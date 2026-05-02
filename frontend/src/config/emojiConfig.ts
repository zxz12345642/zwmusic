export const emojiMap = {
  "#05FC76FD9FB5A155AC2660C55A68448D":
    '<img src="/emoji/05FC76FD9FB5A155AC2660C55A68448D.jpg" style="width:48px;height:48px;" />',
  "#07FB6B2CFA74D8502CE0D919FA98F6D6":
    '<img src="/emoji/07FB6B2CFA74D8502CE0D919FA98F6D6.jpg" style="width:48px;height:48px;" />',
  "#0B96E9E4CCA90BDC8527A3CA7D52DE7B":
    '<img src="/emoji/0B96E9E4CCA90BDC8527A3CA7D52DE7B.gif" style="width:48px;height:48px;" />',
  "#27799E1C46A944D7F6EB651119A9638E":
    '<img src="/emoji/27799E1C46A944D7F6EB651119A9638E.gif" style="width:48px;height:48px;" />',
  "#36E9CE588DE17E9DD410F4522A6FC0C1":
    '<img src="/emoji/36E9CE588DE17E9DD410F4522A6FC0C1.gif" style="width:48px;height:48px;" />',
  "#4345E059F1C98944849B3D72FAA35B93":
    '<img src="/emoji/4345E059F1C98944849B3D72FAA35B93.png" style="width:48px;height:48px;" />',
  "#43493FBAD4BE570E01D7E5859D289FA3":
    '<img src="/emoji/43493FBAD4BE570E01D7E5859D289FA3.jpg" style="width:48px;height:48px;" />',
  "#451736E08FD7BB9A2AF77DCC6ED2CEA9":
    '<img src="/emoji/451736E08FD7BB9A2AF77DCC6ED2CEA9.jpg" style="width:48px;height:48px;" />',
  "#572E303FAB9D461F7BD916D8C9CD9716":
    '<img src="/emoji/572E303FAB9D461F7BD916D8C9CD9716.jpg" style="width:48px;height:48px;" />',
  "#58619366EFC013E79985FA72FFFEB9FA":
    '<img src="/emoji/58619366EFC013E79985FA72FFFEB9FA.jpg" style="width:48px;height:48px;" />',
  "#6DFFC1836B340C88E5090427D2AAD346":
    '<img src="/emoji/6DFFC1836B340C88E5090427D2AAD346.gif" style="width:48px;height:48px;" />',
  "#7E19EDB36A6DDD919FFF05D220D0725A":
    '<img src="/emoji/7E19EDB36A6DDD919FFF05D220D0725A.gif" style="width:48px;height:48px;" />',
  "#7EBB553E60EA00C71972A768A5628004":
    '<img src="/emoji/7EBB553E60EA00C71972A768A5628004.jpg" style="width:48px;height:48px;" />',
  "#824200A993C5A294F8EBE09E6053CEFB":
    '<img src="/emoji/824200A993C5A294F8EBE09E6053CEFB.jpg" style="width:48px;height:48px;" />',
  "#82EF396D79520E586F968780843168F0":
    '<img src="/emoji/82EF396D79520E586F968780843168F0.jpg" style="width:48px;height:48px;" />',
  "#842A554022472BBBCC79C0C11E2BEBE0":
    '<img src="/emoji/842A554022472BBBCC79C0C11E2BEBE0.jpg" style="width:48px;height:48px;" />',
  "#860A6595D75AE5B813566617D2AB9C34":
    '<img src="/emoji/860A6595D75AE5B813566617D2AB9C34.jpg" style="width:48px;height:48px;" />',
  "#9BA7996ACBC39F25D9C90143EFA3F48E":
    '<img src="/emoji/9BA7996ACBC39F25D9C90143EFA3F48E.jpg" style="width:48px;height:48px;" />',
  "#A8BA14DECFC08D6012DECE5ADF3A0D3B":
    '<img src="/emoji/A8BA14DECFC08D6012DECE5ADF3A0D3B.jpg" style="width:48px;height:48px;" />',
  "#BB765BAFC6615502EB4BFE52351FE4CD":
    '<img src="/emoji/BB765BAFC6615502EB4BFE52351FE4CD.jpg" style="width:48px;height:48px;" />',
  "#C6EFACB3F600510534A52A573B50A564":
    '<img src="/emoji/C6EFACB3F600510534A52A573B50A564.jpg" style="width:48px;height:48px;" />',
  "#CAA8FBC12AC6B4ACCB462D588411BE6C":
    '<img src="/emoji/CAA8FBC12AC6B4ACCB462D588411BE6C.jpg" style="width:48px;height:48px;" />',
  "#D4EDD32BC6CF3047ABD9238C027D9D2A":
    '<img src="/emoji/D4EDD32BC6CF3047ABD9238C027D9D2A.jpg" style="width:48px;height:48px;" />',
  "#D9FFC84A9E3CC7130BE6FAFF99D77477":
    '<img src="/emoji/D9FFC84A9E3CC7130BE6FAFF99D77477.gif" style="width:48px;height:48px;" />',
  "#E5292D4AB72C2CC46E9BFA9BC2FB30E3":
    '<img src="/emoji/E5292D4AB72C2CC46E9BFA9BC2FB30E3.jpg" style="width:48px;height:48px;" />',
  "#happy":
    '<img src="/emoji/happy.jpg" style="width:48px;height:48px;" />',
};

// 预编译正则表达式（性能优化核心）
// 生成匹配所有表情码的正则，比如 /#123|#456|#789/g
export const emojiRegex = new RegExp(
  Object.keys(emojiMap)
    .map((code) => escapeRegExp(code))
    .join("|"),
  "g",
);

// 正则转义工具函数（处理表情码中可能的特殊字符）
function escapeRegExp(str: string) {
  return str.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}
