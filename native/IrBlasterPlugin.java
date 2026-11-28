package com.xiaomi.lgremote;

import android.content.Context;
import android.hardware.ConsumerIrManager;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.util.ArrayList;
import java.util.List;

@CapacitorPlugin(name = "IrBlaster")
public class IrBlasterPlugin extends Plugin {

    private ConsumerIrManager irManager;

    @Override
    public void load() {
        irManager = (ConsumerIrManager) getContext().getSystemService(Context.CONSUMER_IR_SERVICE);
    }

    @PluginMethod
    public void hasIrEmitter(PluginCall call) {
        JSObject ret = new JSObject();
        boolean available = (irManager != null && irManager.hasIrEmitter());
        ret.put("available", available);
        call.resolve(ret);
    }

    @PluginMethod
    public void transmitNecHex(PluginCall call) {
        String hexCode = call.getString("hex");
        if (hexCode == null || hexCode.isEmpty()) {
            call.reject("HEX code is required");
            return;
        }

        if (irManager == null || !irManager.hasIrEmitter()) {
            call.reject("ИК-передатчик не обнаружен на устройстве");
            return;
        }

        try {
            long code = Long.decode(hexCode);
            int[] pattern = encodeNecPattern(code);
            irManager.transmit(38000, pattern);

            JSObject ret = new JSObject();
            ret.put("sent", true);
            ret.put("hex", hexCode);
            call.resolve(ret);
        } catch (Exception e) {
            call.reject("Ошибка отправки ИК-сигнала: " + e.getMessage());
        }
    }

    private int[] encodeNecPattern(long code) {
        List<Integer> pulses = new ArrayList<>();
        pulses.add(9000);
        pulses.add(4500);

        for (int i = 31; i >= 0; i--) {
            pulses.add(560);
            if (((code >> i) & 1L) == 1L) {
                pulses.add(1690);
            } else {
                pulses.add(560);
            }
        }

        pulses.add(560);

        int[] result = new int[pulses.size()];
        for (int i = 0; i < pulses.size(); i++) {
            result[i] = pulses.get(i);
        }
        return result;
    }
}
