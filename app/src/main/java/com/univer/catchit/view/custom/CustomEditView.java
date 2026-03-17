package com.univer.catchit.view.custom;//package com.thefirstteam.personalcolor.view.custom;

import static android.view.inputmethod.EditorInfo.IME_ACTION_DONE;

import android.content.Context;
import android.content.res.TypedArray;
import android.telephony.PhoneNumberFormattingTextWatcher;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;


import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.databinding.ViewEditboxBinding;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;


public class CustomEditView extends FrameLayout {

    private ViewEditboxBinding binding;

    private String hintTitle;
    private String errorTitle;
    private String guideTitle;
    private boolean isPassword;
    private boolean isEmail;
    private boolean isPhone;
    private boolean isNumber;
    private boolean isMultiline;
    private boolean isMultiline2;
    private boolean isSearchIcon;
    private boolean isMonry;
    private int maxLength;
    private String id;
    private String rightTitle;
    private boolean isDone;
    private boolean isReadOnly;
    private boolean isDelete;
    private boolean isBgline;



    public CustomEditView(Context context) {
        super(context);
        init();
    }

    public CustomEditView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setAttrs(context,attrs);
        init();
    }

    public CustomEditView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setAttrs(context,attrs);
        init();
    }


    private void setAttrs(Context context, @Nullable AttributeSet attrs)
    {
        TypedArray typedArray = context.getTheme().obtainStyledAttributes(attrs, R.styleable.CustomEditView, 0, 0);
        try
        {
            hintTitle   = typedArray.getString(R.styleable.CustomEditView_hintTitle);
            errorTitle  = typedArray.getString(R.styleable.CustomEditView_errorTitle);
            guideTitle  = typedArray.getString(R.styleable.CustomEditView_guideTitle);
            isPassword  = typedArray.getBoolean(R.styleable.CustomEditView_isPassword,false);
            isEmail     = typedArray.getBoolean(R.styleable.CustomEditView_isEmail,false);
            isDone  =   typedArray.getBoolean(R.styleable.CustomEditView_isDone,false);
            isPhone     = typedArray.getBoolean(R.styleable.CustomEditView_isPhone,false);
            isMonry     = typedArray.getBoolean(R.styleable.CustomEditView_isMonry,false);
            isReadOnly = typedArray.getBoolean(R.styleable.CustomEditView_isReadOnly,false);
            isNumber    = typedArray.getBoolean(R.styleable.CustomEditView_isNumber,false);
            maxLength   = typedArray.getInt(R.styleable.CustomEditView_maxLength,-1);
            isMultiline = typedArray.getBoolean(R.styleable.CustomEditView_isMultiline,false);
            isMultiline2 = typedArray.getBoolean(R.styleable.CustomEditView_isMultiline2,false);
            isBgline = typedArray.getBoolean(R.styleable.CustomEditView_isBgline,false);
            isSearchIcon= typedArray.getBoolean(R.styleable.CustomEditView_isSearchIcon,false);
            isDelete= typedArray.getBoolean(R.styleable.CustomEditView_isDelete,false);
            rightTitle = typedArray.getString(R.styleable.CustomEditView_rightTitle);
        } finally
        {
            typedArray.recycle();
        }
    }

    public void init() {
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = ViewEditboxBinding.inflate(inflater);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        binding.getRoot().setLayoutParams(params);
        addView(binding.getRoot());

        binding.llEditDelete.setVisibility(View.GONE);
        binding.edCommon.setHint(hintTitle);
        if(isPassword){
            if(isNumber){
                binding.edCommon.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            }else{
                binding.edCommon.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
        }
        else if(isEmail){
            binding.edCommon.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        }
        else if(isPhone){
            binding.edCommon.setInputType(InputType.TYPE_CLASS_PHONE);
            binding.edCommon.addTextChangedListener(new PhoneNumberFormattingTextWatcher());

        }
        else if(isNumber){
            binding.edCommon.setInputType(InputType.TYPE_CLASS_NUMBER);
        }
        else{
            binding.edCommon.setInputType(InputType.TYPE_CLASS_TEXT);
        }

        if(maxLength>0){
            binding.edCommon.setFilters(new InputFilter[] { new InputFilter.LengthFilter(maxLength) });
        }
        if(isMultiline || isMultiline2){
            binding.edCommon.setLines(10);
            binding.edCommon.setInputType(InputType.TYPE_TEXT_FLAG_IME_MULTI_LINE);
            binding.edCommon.setGravity(Gravity.TOP);
            binding.edCommon.setSingleLine(false);
            binding.edCommon.setImeOptions(EditorInfo.IME_FLAG_NO_ENTER_ACTION);
            binding.viewLastLine.setVisibility(View.GONE);
            if(isMultiline){
                binding.llEditBox.setBackgroundResource(R.drawable.bg_input_multi);
                LinearLayout.LayoutParams params1 = (LinearLayout.LayoutParams) binding.edCommon.getLayoutParams();
                int margin = (int) (16 * DefineUtil.DESTINY);
                params1.setMargins(margin,margin,margin,margin);
                binding.edCommon.setLayoutParams(params1);
            }
        }
        if(isDone){
            binding.edCommon.setImeOptions(EditorInfo.IME_ACTION_DONE);
        }

        if(isBgline){
            binding.llEditBox.setBackgroundResource(R.drawable.bg_input_multi);
        }

        binding.edCommon.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                binding.viewLastLine.setSelected(b);

            }
        });

        binding.edCommon.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if(isDelete){
                    if(charSequence!=null &&
                            charSequence.toString().length() >0){ // 단어 수정 시
                        binding.llEditDelete.setVisibility(View.VISIBLE);
                    }else{
                        binding.llEditDelete.setVisibility(View.GONE);
                    }
                }

                if(!TextUtil.isNull(id)){
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.EDIT_INPUT_START,id));
                }else{
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.EDIT_INPUT_START));
                }



            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.llEditDelete.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.edCommon.setText(null);
            }
        });

        binding.edCommon.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if(i == IME_ACTION_DONE){
                    if(!TextUtil.isNull(id)){
                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.EDIT_INPUT_DONE,id));
                    }else{
                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.EDIT_INPUT_DONE));
                    }
                }
                return false;
            }
        });
        if(isReadOnly){
            binding.edCommon.setEnabled(false);
        }
//        binding.imgEditSearch.setVisibility(View.GONE);
//        if(isSearchIcon){
//            binding.edCommon.setSingleLine();
//            binding.edCommon.setImeOptions(IME_ACTION_DONE);
//            binding.imgEditSearch.setVisibility(View.VISIBLE);
//            binding.imgEditSearch.setOnClickListener(new OnClickListener() {
//                @Override
//                public void onClick(View view) {
//                    if(!TextUtil.isNull(id)){
//                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.EDIT_INPUT_DONE,id));
//                    }else{
//                        EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.EDIT_INPUT_DONE));
//                    }
//
//                }
//            });
//        }
//
        binding.txtRightTitle.setVisibility(View.GONE);
        if(!TextUtil.isNull(rightTitle)){
            binding.txtRightTitle.setVisibility(View.VISIBLE);
            binding.txtRightTitle.setText(rightTitle);
        }
        binding.txtRightTitle.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.EDIT_INPUT_RIGHT_CLICK,id));
            }
        });


    }
    public void setHintTitle(String str){binding.edCommon.setHint(str);}
    public String getString(){
        return binding.edCommon.getText().toString();
    }
    public void setString(String str) {
        binding.edCommon.setText(str);
        if(!TextUtil.isNull(str)) binding.edCommon.setSelection(str.length());

    }
    public void setInputType(int inputType){
        binding.edCommon.setText(null);
        binding.edCommon.setInputType(inputType);

    }
    public void setEnable(boolean isEnable){
        binding.edCommon.setEnabled(isEnable);
    }
    public void setViewId(String id){
        this.id = id;
    }
    public void showKeyboard(BaseActivity baseActivity){
        baseActivity.showKeyboard(binding.edCommon);
    }
    public void hiddenKeyboard(BaseActivity baseActivity){
        baseActivity.hiddenKeyboard(binding.edCommon);
    }
    public void setErrorBg(boolean isError){
        binding.llEditBox.setSelected(isError);
    }

    public void setRightTitle(String title){
        this.rightTitle = title;
        binding.txtRightTitle.setText(rightTitle);
    }
    public void setRightTitleEnable(boolean isEnable){
        binding.txtRightTitle.setEnabled(isEnable);
    }
    public boolean isRightTitleEnable(){
        return  binding.txtRightTitle.isEnabled();
    }
    public void setRightTitleVisible(int visible){
        binding.txtRightTitle.setVisibility(visible);
    }

    public int isRightTitleVisible(){
        return binding.txtRightTitle.getVisibility();
    }




    public void clearFocus(){
        binding.edCommon.clearFocus();
    }

}
