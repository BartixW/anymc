import { A } from '@solidjs/router';
import { JSX, JSXElement, Show, splitProps } from 'solid-js';

export type ButtonType = 'Hero' | 'Primary' | 'Secondary' | 'Destructive' | 'Dark';

export interface ButtonProps extends JSX.ButtonHTMLAttributes<HTMLButtonElement> {
  children?: JSXElement;
  buttonStyle?: ButtonType;
  disabled?: boolean;
  onClick?: (e: MouseEvent) => void;
  class?: string;
  rootClass?: string;
  href?: string;
  external?: boolean;
  target?: string;
  rel?: string;
  download?: string;
  hreflang?: string;
}

const BUTTON_OUTER_CLASSES: Record<ButtonType, string> = {
  Hero: `
    bg-button-primary-outer-border text-button-primary-text
    hover:bg-button-primary-hover-outer-border hover:text-button-primary-hover-text
    active:bg-button-primary-pressed-outer-border active:text-button-primary-pressed-text
  `,
  Primary: `
    bg-button-primary-outer-border text-button-primary-text
    hover:bg-button-primary-hover-outer-border hover:text-button-primary-hover-text
    active:bg-button-primary-pressed-outer-border active:text-button-primary-pressed-text
  `,
  Secondary: `
    bg-button-secondary-outer-border text-button-secondary-text
    hover:bg-button-secondary-hover-outer-border hover:text-button-secondary-hover-text
    active:bg-button-secondary-pressed-outer-border active:text-button-secondary-pressed-text
  `,
  Destructive: `
    bg-button-destructive-outer-border text-button-destructive-text
    hover:bg-button-destructive-hover-outer-border hover:text-button-destructive-hover-text
    active:bg-button-destructive-pressed-outer-border active:text-button-destructive-pressed-text
  `,
  Dark: `
    bg-button-dark-outer-border text-button-dark-text
    hover:bg-button-dark-hover-outer-border hover:text-button-dark-hover-text
    active:bg-button-dark-pressed-outer-border active:text-button-dark-pressed-text
  `,
};

const BUTTON_INNER_CLASSES: Record<ButtonType, string> = {
  Hero: `
    bg-button-primary-background border-button-primary-border
    shadow-[0_4px_0_0_var(--tw-shadow-color)] shadow-button-primary-shadow
    hover:bg-button-primary-hover-background hover:border-button-primary-hover-border
    hover:shadow-button-primary-hover-shadow
    active:bg-button-primary-pressed-background active:border-button-primary-pressed-border
    active:shadow-none
  `,
  Primary: `
    bg-button-primary-background border-button-primary-border
    shadow-[0_4px_0_0_var(--tw-shadow-color)] shadow-button-primary-shadow
    hover:bg-button-primary-hover-background hover:border-button-primary-hover-border
    hover:shadow-button-primary-hover-shadow
    active:bg-button-primary-pressed-background active:border-button-primary-pressed-border
    active:shadow-none
  `,
  Secondary: `
    bg-button-secondary-background border-button-secondary-border
    shadow-[0_4px_0_0_var(--tw-shadow-color)] shadow-button-secondary-shadow
    hover:bg-button-secondary-hover-background hover:border-button-secondary-hover-border
    hover:shadow-button-secondary-hover-shadow
    active:bg-button-secondary-pressed-background active:border-button-secondary-pressed-border
    active:shadow-none
  `,
  Destructive: `
    bg-button-destructive-background border-button-destructive-border
    shadow-[0_4px_0_0_var(--tw-shadow-color)] shadow-button-destructive-shadow
    hover:bg-button-destructive-hover-background hover:border-button-destructive-hover-border
    hover:shadow-button-destructive-hover-shadow
    active:bg-button-destructive-pressed-background active:border-button-destructive-pressed-border
    active:shadow-none
  `,
  Dark: `
    bg-button-dark-background border-button-dark-border
    shadow-[0_4px_0_0_var(--tw-shadow-color)] shadow-button-dark-shadow
    hover:bg-button-dark-hover-background hover:border-button-dark-hover-border
    hover:shadow-button-dark-hover-shadow
    active:bg-button-dark-pressed-background active:border-button-dark-pressed-border
    active:shadow-none
  `,
};

export function Button(props: ButtonProps) {
  const [local, rest] = splitProps(props, [
    'children',
    'buttonStyle',
    'disabled',
    'onClick',
    'class',
    'rootClass',
    'href',
    'external',
    'target',
    'rel',
    'download',
    'hreflang',
  ]);

  const buttonType = () => local.buttonStyle ?? 'Secondary';
  const isDisabled = () => local.disabled ?? false;

  const controlClasses = () => `
    relative box-border flex h-10 items-center justify-center
    transition-none select-none outline-none focus-visible:z-10
    focus-visible:outline focus-visible:outline-white focus-visible:outline-offset-2
    px-0.5 pt-5 pb-6 active:pb-5 active:translate-y-1
    ${buttonType() === 'Hero' ? 'font-anymc-font text-[24px]' : 'font-f77-minecraft'}
    ${isDisabled() ? 'cursor-not-allowed' : 'cursor-pointer'}
    ${
      isDisabled()
        ? `
          bg-button-disabled-outer-border
          text-button-disabled-text
        `
        : BUTTON_OUTER_CLASSES[buttonType()]
    }
    ${local.class ?? ''}
  `;

  const innerSpan = () => (
    <span
      class={`
        relative flex h-full w-full items-center justify-center px-4 py-4
        /* Inner Bevel - wstawka 2px border wewnątrz buttona */
        border-2 style-solid
        ${
          isDisabled()
            ? 'bg-button-disabled-background border-button-disabled-border shadow-none'
            : BUTTON_INNER_CLASSES[buttonType()]
        }
      `}
    >
      {local.children}
    </span>
  );

  return (
    /* Zewnętrzny kontener odpowiadający rootModifier oraz przesunięciu 4px (top padding) przy wciśnięciu */
    <div
      class={`inline-block group ${local.rootClass ?? ''}`}
      class:pt-1={false} /* Rezerwa pod stan active dla płynności layoutu */
    >
      <Show
        when={local.href}
        fallback={
          <button
            type="button"
            disabled={isDisabled()}
            onClick={(e) => !isDisabled() && local.onClick?.(e)}
            {...rest}
            class={controlClasses()}
          >
            {innerSpan()}
          </button>
        }
      >
        {(href) => (
          <Show
            when={local.external}
            fallback={
              <A
                href={href()}
                hreflang={local.hreflang}
                class={controlClasses()}
                aria-label={rest['aria-label']}
                onClick={(e) => local.onClick?.(e)}
              >
                {innerSpan()}
              </A>
            }
          >
            <a
              href={href()}
              hreflang={local.hreflang}
              target={local.target ?? '_blank'}
              rel={local.rel ?? 'noopener noreferrer'}
              download={local.download}
              class={controlClasses()}
              aria-label={rest['aria-label']}
              onClick={(e) => local.onClick?.(e)}
            >
              {innerSpan()}
            </a>
          </Show>
        )}
      </Show>
    </div>
  );
}
