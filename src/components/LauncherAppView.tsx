import { createSignal, For, JSX, Show, splitProps } from "solid-js";
import { Portal } from "solid-js/web";
import { Button } from "./Button";
import appIcon from "~/assets/app_icon.png?inline";
import minimizeIcon from "~/assets/ic_minimize.webp?inline";
import maximizeIcon from "~/assets/ic_maximize.webp?inline";
import closeIcon from "~/assets/ic_close.webp?inline";
import profileIcon from "~/assets/ic_profile.webp?inline";
import homeIcon from "~/assets/ic_home.webp?inline";
import globeIcon from "~/assets/ic_globe.webp?inline";
import pluginIcon from "~/assets/ic_plugin.webp?inline";
import glassesIcon from "~/assets/ic_glasses.webp?inline";
import packageIcon from "~/assets/ic_package.webp?inline";
import settingsIcon from "~/assets/ic_settings.webp?inline";
import chevronUpIcon from "~/assets/ic_chevron_up.webp?inline";
import appBackground from "~/assets/app_bg.webp";
import { t, type Locale } from "~/i18n";

type LauncherAppViewProps = JSX.IntrinsicElements["div"] & {
  locale?: Locale;
};

export default function LauncherAppView(props: LauncherAppViewProps) {
  const [splitted, rest] = splitProps(props, ["class", "locale"]);
  const versionOptions = [
    { label: "launcherVersionRelease", description: "launcherVersionReleaseDescription" },
    { label: "launcherVersionSnapshot", description: "launcherVersionSnapshotDescription" },
    { label: "launcherVersionFabric", description: "launcherVersionFabricDescription" },
  ] as const;
  const [selectedVersion, setSelectedVersion] = createSignal<(typeof versionOptions)[number]>(versionOptions[0]);
  const [versionMenuOpen, setVersionMenuOpen] = createSignal(false);
  const [versionPopupPosition, setVersionPopupPosition] = createSignal({ top: "0px", left: "0px", width: "0px" });
  let versionButton: HTMLButtonElement | undefined;

  const toggleVersionMenu = () => {
    if (versionMenuOpen()) {
      setVersionMenuOpen(false);
      return;
    }

    if (!versionButton) return;

    const bounds = versionButton.getBoundingClientRect();
    setVersionPopupPosition({
      top: `${bounds.top}px`,
      left: `${bounds.left}px`,
      width: `${bounds.width + 4}px`,
    });
    setVersionMenuOpen(true);
  };

  return (
    <div
      role="region"
      aria-label={t("launcherPreviewLabel", splitted.locale)}
      class={"flex flex-col bg-background-dirt " + (splitted.class ?? "")}
      {...rest}
    >
      <div class="flex flex-row justify-between">
        <div class="flex">
          <img class="mr-2 w-9.5 rendering-pixelated" width={38} height={38} src={appIcon} alt="" aria-hidden="true" />
          <span class="font-anymc-font text-white text-[24px]">ANYMC LAUNCHER</span>
        </div>
        <div class="flex" aria-hidden="true">
          <img src={minimizeIcon} width={16} height={16} alt="" class="m-2.5 h-4 w-4 rendering-pixelated" />
          <img src={maximizeIcon} width={16} height={16} alt="" class="m-2.5 h-4 w-4 rendering-pixelated" />
          <img src={closeIcon} width={16} height={16} alt="" class="m-2.5 h-4 w-4 rendering-pixelated" />
        </div>
      </div>

      <div class="flex h-full flex-row">
        <div class="flex h-full w-57.5 flex-col justify-between">
          <div>
            <SidebarItem selected={false} icon={profileIcon}>{t("launcherProfile", splitted.locale)}</SidebarItem>
            <SidebarItem selected={true} icon={homeIcon}>{t("launcherHome", splitted.locale)}</SidebarItem>
            <SidebarItem selected={false} icon={globeIcon}>{t("launcherWorlds", splitted.locale)}</SidebarItem>
            <SidebarItem selected={false} icon={pluginIcon}>{t("launcherMods", splitted.locale)}</SidebarItem>
            <SidebarItem selected={false} icon={glassesIcon}>{t("launcherShaders", splitted.locale)}</SidebarItem>
            <SidebarItem selected={false} icon={packageIcon}>{t("launcherResourcePacks", splitted.locale)}</SidebarItem>
          </div>

          <SidebarItem selected={false} icon={settingsIcon}>{t("launcherSettings", splitted.locale)}</SidebarItem>
        </div>

        <div class="relative w-full">
          <img
            src={appBackground}
            width={1008}
            height={527}
            alt={t("launcherBackgroundAlt", splitted.locale)}
            class="object-cover"
            fetchpriority="high"
          />
          <span class="absolute left-4 top-4 bg-black/70 pb-1 pl-2 pr-2 pt-1 font-f77-minecraft text-white">
            {t("launcherGreeting", splitted.locale)}
          </span>
          <div class="absolute bottom-11.5 left-[50%] flex translate-x-[-50%]">
            <Button buttonStyle="Hero" class="w-64">{t("launcherPlay", splitted.locale)}</Button>
            <Button buttonStyle="Primary" aria-label={t("launcherVersionPicker", splitted.locale)}>
              <img src={chevronUpIcon} width={16} height={16} alt="" aria-hidden="true" class="w-4 rendering-pixelated" />
            </Button>
          </div>
          <div class="flex h-17 w-full items-center justify-between">
            <div class="relative flex-1">
              <Button
                ref={(element) => {
                  versionButton = element;
                }}
                buttonStyle="Dark"
                class="w-full"
                rootClass="w-full"
                aria-label={t("launcherVersionPicker", splitted.locale)}
                aria-haspopup="listbox"
                aria-expanded={versionMenuOpen()}
                onClick={toggleVersionMenu}
              >
                <div class="flex w-full items-center justify-between gap-2 text-left">
                  <span class="min-w-0 flex-1 truncate">{t(selectedVersion().label, splitted.locale)}</span>
                  <img
                    src={chevronUpIcon}
                    width={16}
                    height={16}
                    alt=""
                    aria-hidden="true"
                    class={`h-4 w-4 shrink-0 rendering-pixelated ${versionMenuOpen() ? "" : "rotate-180"}`}
                  />
                </div>
              </Button>
              <Show when={versionMenuOpen()}>
                <Portal>
                  <div
                    class="fixed inset-0 z-[100]"
                    onPointerDown={(event) => {
                      if (event.target === event.currentTarget) setVersionMenuOpen(false);
                    }}
                    onKeyDown={(event) => {
                      if (event.key === "Escape") setVersionMenuOpen(false);
                    }}
                  >
                    <div
                      class="fixed z-[101] max-h-[400px] overflow-y-auto border-2 border-dropdown-border bg-dropdown-background p-0.5"
                      style={versionPopupPosition()}
                      role="listbox"
                      aria-label={t("launcherVersionPicker", splitted.locale)}
                    >
                      <For each={versionOptions}>
                        {(option) => {
                          const isSelected = () => selectedVersion() === option;
                          return (
                            <button
                              type="button"
                              role="option"
                              aria-selected={isSelected()}
                              class={`flex w-full items-center text-left focus-visible:outline focus-visible:outline-1 focus-visible:outline-white ${
                                isSelected()
                                  ? "bg-button-primary-background/20"
                                  : "hover:bg-dropdown-inner-border focus-visible:bg-dropdown-inner-border"
                              }`}
                              onClick={() => {
                                setSelectedVersion(option);
                                setVersionMenuOpen(false);
                              }}
                            >
                              <span class="min-w-0 flex-1 px-3 py-2">
                                <span class="block font-f77-minecraft text-sm text-dropdown-text">
                                  {t(option.label, splitted.locale)}
                                </span>
                                <span class="mt-1 block font-f77-minecraft text-xs text-text-secondary">
                                  {t(option.description, splitted.locale)}
                                </span>
                              </span>
                            </button>
                          );
                        }}
                      </For>
                    </div>
                  </div>
                </Portal>
              </Show>
            </div>
            <div class="flex-1" />
            <span class="flex-1 text-right text-[10px] leading-tight text-text-secondary">
              {t("launcherDisclaimerFirst", splitted.locale)}
              <br />
              {t("launcherDisclaimerSecond", splitted.locale)}
            </span>
          </div>
        </div>
      </div>
    </div>
  );
}

type SidebarItemProps = Omit<JSX.IntrinsicElements["div"], "children"> & {
  selected: boolean;
  icon: string;
  children: string;
};

function SidebarItem(props: SidebarItemProps) {
  const [splitted, rest] = splitProps(props, ["class", "icon", "selected"]);

  return (
    <div
      class={
        "flex items-center gap-2 border-l-4 border-l-transparent p-3 pl-2.5 " +
        (splitted.selected ? "border-l-white " : "") +
        (splitted.class ?? "")
      }
      {...rest}
    >
      <img src={splitted.icon} width={32} height={32} alt="" aria-hidden="true" class="h-8 w-8 rendering-pixelated" />
      <span class="text-left font-f77-minecraft text-white">{rest.children}</span>
    </div>
  );
}
