package com.inza.twoh.command.agent.local;

/**
 * The review network reads an independent copy of the COMPLETE request
 * with a compact proposed action and role markings. A marking replaces
 * one registry/number/player token. The token's type and position survive;
 * its exact Minecraft value never comes from the network.
 */
final class BindingReader {
    private static final int OP = 0xe000;
    private static final int ROLE = 0xe100;
    private static final String TYPES = "IMBKSHNUPRT";
    private BindingReader() {}

    // Opcode zero means read for intent only, without a proposed command.
    static SemanticModel.Prediction review(SemanticModel.Network model, String tokens, int code, int[] roles) {
        if (model == null || tokens == null || tokens.length() > SlotSequence.LIMIT || code < 0 || code >= 96)
            return null;
        char[] marked = new char[tokens.length()+1];
        tokens.getChars(0, tokens.length(), marked, 1);
        marked[0] = (char) (OP + code);
        if (code != 0) {
            if (roles == null || roles.length != 4) return null;
            for (int r = 0; r < roles.length; r++) {
                int offset = roles[r];
                if (offset == 0) continue;
                if (offset < 0 || offset >= marked.length) return null;
                int kind = TYPES.indexOf(marked[offset]);
                // Reusing the same argument for two roles is also invalid.
                if (kind < 0) return null;
                marked[offset] = (char) (ROLE + r * 16 + kind);
            }
        }
        return model.predict(new String(marked));
    }
}
