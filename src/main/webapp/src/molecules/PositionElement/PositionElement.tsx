import { Position } from "../../model/position"
import { NewTransactionPanel } from "../NewTransactionPanel/NewTransactionPanel";
import { useNavigate } from "react-router";
import { GoToButton } from "../../atoms/GoToButton/GoToButton";

interface PositionElementProps {
    position: Position;
}

export const PositionElement = (props: PositionElementProps) => {
    const { name, id } = props.position
    const navigate = useNavigate()

    const moveToPosition = (id: number) => {
        navigate(`position/${id}`)
    }

    return <div>
        <GoToButton kind="position" caption={name} onClick={() => moveToPosition(id)} />
        <NewTransactionPanel position={props.position} />
    </div>
}