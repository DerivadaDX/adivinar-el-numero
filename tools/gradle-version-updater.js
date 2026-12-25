const VERSION_NAME = /(versionName = ")([^"]+)(")/;
const VERSION_CODE = /(versionCode = )(\d+)/;

module.exports.readVersion = (contents) => contents.match(VERSION_NAME)[2];

module.exports.writeVersion = (contents, version) =>
  contents
    .replace(VERSION_NAME, `$1${version}$3`)
    .replace(VERSION_CODE, (_, prefix, code) => prefix + (Number(code) + 1));
